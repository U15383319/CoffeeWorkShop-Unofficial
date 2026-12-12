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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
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
        var tank = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.above(), Direction.WEST);
        helper.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.SIMULATE) == 0
                && tank.fill(new FluidStack(Fluids.WATER, 2000), FluidAction.SIMULATE) == 1000, "Tank filtering");
        helper.assertTrue(!top.isItemValid(0, new ItemStack(Items.DIRT)) && !side.isItemValid(0, item("soda"))
                && !top.isItemValid(1, item("cup_glass")) && !bottom.isItemValid(0, item("soda")), "Port filtering");
        helper.assertTrue(side.insertItem(3, new ItemStack(Items.WATER_BUCKET), false).isEmpty(), "Water rejected");
        for (int cup = 1; cup <= 8; cup++) {
            helper.assertTrue(top.insertItem(0, item("soda"), false).isEmpty()
                    && side.insertItem(1, item("cup_glass"), false).isEmpty(), "Inputs rejected");
            helper.assertTrue(bottom.extractItem(0, 1, true).isEmpty(), "Raw ingredient exposed");
            for (int tick = 0; tick < 100; tick++) {
                MachineBlockEntity.serverTick(level, pos, level.getBlockState(pos), machine);
            }
            helper.assertTrue(bottom.extractItem(2, 1, false).is(ModItems.get("soda_drink").get()), "Cup " + cup);
            helper.assertTrue(tank.getFluidInTank(0).getAmount() == 1000 - cup * 125, "Water after cup " + cup);
        }
        helper.assertTrue(bottom.extractItem(3, 1, false).is(Items.BUCKET), "Missing bucket");
        helper.assertTrue(tank.fill(new FluidStack(Fluids.WATER, 250), FluidAction.EXECUTE) == 250, "Pipe refill");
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
