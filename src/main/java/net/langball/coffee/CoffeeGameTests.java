package net.langball.coffee;

import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModItems;
import net.langball.coffee.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
