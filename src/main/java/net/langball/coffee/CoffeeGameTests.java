package net.langball.coffee;

import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModItems;
import net.langball.coffee.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CoffeeWork.MODID)
@PrefixGameTestTemplate(false)
public final class CoffeeGameTests {
    @GameTest(template = "empty")
    public static void loadBaseRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var files = net.minecraft.resources.FileToIdConverter.json("recipe");
        var resources = files.listMatchingResources(level.getServer().getResourceManager());
        for (var file : resources.keySet()) {
            var id = files.fileToId(file);
            if (id.getNamespace().equals(CoffeeWork.MODID) && !id.getPath().startsWith("compat/")) {
                helper.assertTrue(level.getRecipeManager().byKey(id).isPresent(), "Failed to load " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 160)
    public static void processMilk(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var kind : MachineBlock.Kind.values()) {
            helper.assertTrue(!level.getRecipeManager().getAllRecipesFor(ModRecipes.type(kind).get()).isEmpty(),
                    "Missing recipes for " + kind);
        }
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.get("coffeemachine_off").get());
        var items = level.getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), null);
        helper.assertTrue(items != null, "Missing machine inventory");
        helper.assertTrue(items.insertItem(MachineBlockEntity.SLOT_INPUT, new ItemStack(Items.MILK_BUCKET), false)
                .isEmpty(), "Milk bucket rejected");
        helper.succeedWhen(() -> {
            helper.assertTrue(items.getStackInSlot(MachineBlockEntity.SLOT_OUTPUT).is(ModItems.get("milk_form").get()),
                    "Missing milk foam");
            helper.assertTrue(items.getStackInSlot(MachineBlockEntity.SLOT_INPUT).is(Items.BUCKET),
                    "Missing empty bucket");
        });
    }

    private static ItemStack item(String id) {
        return new ItemStack(ModItems.get(id).get());
    }

    @GameTest(template = "empty")
    public static void fullDrinksOnly(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var other : List.of(List.of(item("syrup_vanilla")), List.of(item("plate")),
                List.of(item("espresso"), item("ice_slag")))) {
            var soda = item("soda_drink");
            var grid = new java.util.ArrayList<>(other);
            grid.add(soda);
            var recipes = level.getRecipeManager();
            helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(grid.size(), 1, grid), level)
                    .isPresent(), "Full drink rejected with " + other);
            CustomData.update(DataComponents.CUSTOM_DATA, soda, tag -> tag.putInt("CoffeeWorkServingsUsed", 1));
            helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(grid.size(), 1, grid), level)
                    .isEmpty(), "Partial drink accepted with " + other);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sodaAutomation(GameTestHelper helper) {
        var level = helper.getLevel();
        var local = new BlockPos(1, 1, 1);
        var pos = helper.absolutePos(local);
        helper.setBlock(local, ModBlocks.get("soda_machine_bottom").get());
        helper.setBlock(local.above(), ModBlocks.get("soda_machine_top").get());
        var machine = (MachineBlockEntity) level.getBlockEntity(pos);
        var top = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.above(), Direction.UP);
        var side = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.WEST);
        var bottom = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
        helper.assertTrue(level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.WEST) == null
                && level.getCapability(Capabilities.FluidHandler.BLOCK, pos.above(), Direction.WEST) == null, "Fluid handler");
        helper.assertTrue(!top.isItemValid(0, new ItemStack(Items.DIRT)) && !side.isItemValid(0, item("soda"))
                && !top.isItemValid(3, item("cup_glass")) && !bottom.isItemValid(0, item("soda"))
                && !top.isItemValid(1, new ItemStack(Items.ICE)) && !side.isItemValid(1, new ItemStack(Items.COAL))
                && !side.isItemValid(1, new ItemStack(Items.WATER_BUCKET)), "Port filtering");
        Runnable tick = () -> MachineBlockEntity.serverTick(level, pos, level.getBlockState(pos), machine);
        int cups = 1;
        for (var coolant : List.of(Items.SNOWBALL, Items.ICE, Items.PACKED_ICE, Items.BLUE_ICE)) {
            helper.assertTrue(side.insertItem(1, new ItemStack(coolant), false).isEmpty(), "Coolant rejected");
            tick.run();
            helper.assertTrue(side.getStackInSlot(1).is(coolant), "Idle coolant consumed");
            for (int cup = 0; cup < cups; cup++) {
                helper.assertTrue(top.insertItem(0, item("soda"), false).isEmpty()
                        && side.insertItem(3, item("cup_glass"), false).isEmpty(), "Inputs rejected");
                helper.assertTrue(bottom.extractItem(0, 1, true).isEmpty(), "Raw ingredient exposed");
                for (int t = 0; t < 99; t++) tick.run();
                helper.assertTrue(bottom.getStackInSlot(2).isEmpty(), "Early output");
                tick.run();
                helper.assertTrue(bottom.extractItem(2, 1, false).is(ModItems.get("soda_drink").get()), "Cup " + cup);
            }
            helper.assertTrue(machine.data().get(0) == 1 && side.getStackInSlot(1).isEmpty(), "Duration " + coolant);
            cups *= 2;
        }
        top.insertItem(0, item("soda").copyWithCount(2), false);
        side.insertItem(3, item("cup_glass").copyWithCount(2), false);
        tick.run();
        helper.assertTrue(machine.processingProgress() == 0, "Started without coolant");
        side.insertItem(1, new ItemStack(Items.ICE, 2), false);
        for (int t = 0; t < 210; t++) tick.run();
        helper.assertTrue(machine.data().get(0) == 0 && side.getStackInSlot(1).getCount() == 1
                && top.getStackInSlot(0).getCount() == 1 && side.getStackInSlot(3).getCount() == 1
                && bottom.extractItem(2, 1, false).is(ModItems.get("soda_drink").get()), "Blocked consumption");
        level.destroyBlock(pos.above(), true);
        helper.assertTrue(level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()), "Orphaned machine");
        helper.assertTrue(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(pos).expandTowards(0, 1, 0)).stream()
                .filter(drop -> drop.getItem().is(ModItems.get("soda_machine_bottom").get()))
                .mapToInt(drop -> drop.getItem().getCount()).sum() == 1, "Expected exactly one machine drop");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 160)
    public static void hopperCollectsMilkFoam(GameTestHelper helper) {
        var local = new BlockPos(1, 1, 1);
        helper.setBlock(local.below(), Blocks.HOPPER);
        helper.setBlock(local, ModBlocks.get("coffeemachine_off").get());
        var input = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(local), Direction.UP);
        input.insertItem(0, new ItemStack(Items.MILK_BUCKET), false);
        helper.succeedWhen(() -> {
            helper.assertContainerContains(local.below(), Items.BUCKET);
            helper.assertContainerContains(local.below(), ModItems.get("milk_form").get());
        });
    }

    @GameTest(template = "empty", timeoutTicks = 160)
    public static void hopperCollectsSoda(GameTestHelper helper) {
        var local = new BlockPos(1, 1, 1);
        helper.setBlock(local.below(), Blocks.HOPPER);
        helper.setBlock(local, ModBlocks.get("soda_machine_bottom").get());
        helper.setBlock(local.above(), ModBlocks.get("soda_machine_top").get());
        var pos = helper.absolutePos(local);
        var top = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos.above(), Direction.UP);
        var side = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos.above(), Direction.WEST);
        top.insertItem(0, item("soda"), false);
        side.insertItem(1, new ItemStack(Items.SNOWBALL), false);
        side.insertItem(3, item("cup_glass"), false);
        helper.succeedWhen(() -> helper.assertContainerContains(local.below(), ModItems.get("soda_drink").get()));
    }

    @GameTest(template = "empty")
    public static void fuelAndCooling(GameTestHelper helper) {
        var local = new BlockPos(1, 1, 1);
        for (boolean cold : List.of(true, false)) {
            helper.setBlock(local, ModBlocks.get(cold ? "icecreammachine_off" : "oven_off").get());
            var side = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(local), Direction.EAST);
            helper.assertTrue(side.isItemValid(1, new ItemStack(Items.SNOWBALL)) == cold
                    && side.isItemValid(1, new ItemStack(Items.COAL)) != cold, "Fuel and coolant filtering");
        }
        helper.succeed();
    }
}
