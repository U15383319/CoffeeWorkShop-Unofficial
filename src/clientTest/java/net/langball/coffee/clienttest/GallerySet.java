package net.langball.coffee.clienttest;

import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.block.FourStageCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class GallerySet {
    static final String[] MACHINES = {"grinder_off", "coffeemachine_off", "icecreammachine_off", "roller_off", "oven_off", "soda_machine_bottom"};
    static BlockPos machine(int i) { return new BlockPos(6 + i, 122, 10); }
    private final ServerLevel level;

    private void put(int x, int y, int z, Block block) {
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.PERSISTENT)) state = state.setValue(BlockStateProperties.PERSISTENT, true);
        if (block instanceof FourStageCropBlock crop) state = crop.getStateForAge(crop.getMaxAge());
        if (state.hasProperty(BlockStateProperties.AGE_7)) state = state.setValue(BlockStateProperties.AGE_7, 7);
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }

    private void display(int x, int y, int z, String id) {
        put(x, y, z, ModBlocks.get(id).get());
    }

    GallerySet(ServerLevel level) {
        this.level = level;
        for (int x = -6; x <= 40; x++) {
            for (int z = -5; z <= 23; z++) {
                put(x, 120, z, x <= 15 ? Blocks.SPRUCE_PLANKS : Blocks.GRASS_BLOCK);
                if (z >= 16 || x == -5 || x == 38) {
                    int height = 3 + Math.floorMod(x * 71 + z * 31, 5);
                    for (int i = 1; i <= height; i++)
                        put(x, 120 + i, z, i > 4 && x % 7 < 4 ? Blocks.CHERRY_LEAVES : Blocks.OAK_LEAVES);
                }
            }
        }

        // Oak and spruce espresso bar with a striped awning and a low pastry counter.
        for (int x = 0; x <= 16; x++) {
            for (int y = 121; y <= 127; y++) {
                boolean post = x % 4 == 2;
                put(x, y, 11, post ? Blocks.STRIPPED_SPRUCE_LOG :
                        y == 124 || y == 125 ? Blocks.GLASS : Blocks.SMOOTH_SANDSTONE);
            }
            for (int z = 6; z <= 11; z++)
                put(x, 127, z, x % 2 == 0 ? Blocks.WHITE_WOOL : Blocks.GREEN_WOOL);
            put(x, 126, 6, x % 2 == 0 ? Blocks.WHITE_WOOL : Blocks.GREEN_WOOL);
            put(x, 121, 10, Blocks.BARREL);
            put(x, 124, 10, Blocks.SPRUCE_SLAB);
            if (x % 4 == 0) level.setBlock(new BlockPos(x, 123, 10),
                    Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 2);
            if (x >= 2 && x <= 14) put(x, 121, 7, x % 4 == 2 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.STRIPPED_OAK_WOOD);
            if (x == 2 || x == 14) {
                for (int y = 121; y <= 125; y++) put(x, y, 6, Blocks.DARK_OAK_FENCE);
            }
        }
        for (int i = 0; i < MACHINES.length; i++) display(6 + i, 122, 10, MACHINES[i]);
        display(5, 122, 10, "double_bag_coffee");
        display(11, 123, 10, "soda_machine_top");
        display(12, 122, 10, "coldbrew_pot");

        display(4, 122, 10, "bag_cocoa");
        put(3, 122, 10, Blocks.POTTED_FERN);
        put(13, 122, 10, Blocks.POTTED_POPPY);
        String[] treats = {"cake_lemon", "soda_drink_apple_plate", "cake_schwarzwald",
                "coffee_turkey_plate", "cake_berry", "coffee_latte_plate", "cake_carrot",
                "soda_drink_cola_plate", "mousse_chocolate", "espresso_plate", "cake_redvelvet"};
        for (int i = 0; i < treats.length; i++) display(i + 3, 122, 7, treats[i]);
        for (int x : new int[]{2, 14}) {
            put(x, 122, 7, Blocks.LANTERN);
            put(x, 121, 5, Blocks.BARREL);
            put(x, 122, 5, Blocks.FLOWERING_AZALEA_LEAVES);
        }

        // Small terraced garden beside the cafe.
        for (int x = 17; x <= 34; x++) {
            for (int z = 5; z <= 13; z++) {
                if (x % 4 == 0) {
                    put(x, 120, z, Blocks.DIRT_PATH);
                    continue;
                }
                if (z == 13) {
                    put(x, 121, z, Blocks.OAK_FENCE);
                    if (x % 4 == 1) put(x, 122, z, Blocks.LANTERN);
                } else if (z >= 6) {
                    if (x > 24 && x < 28) put(x, 120, z, Blocks.FARMLAND);
                    display(x, 121, z, x < 24 ? "coffee_tree" : x < 28 ? "vanilla_crop" : "blueberry_bush");
                }
            }
        }
        for (int x : new int[]{18, 23, 29, 34}) {
            for (int y = 121; y < 126; y++) put(x, y, 14, Blocks.CHERRY_LOG);
            for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) {
                if (a*a + b*b <= 11) put(x+a, 125, 14+b, Blocks.CHERRY_LEAVES);
                if (a*a + b*b <= 7) put(x+a, 126, 14+b, Blocks.CHERRY_LEAVES);
            }
        }
        put(24, 121, 9, Blocks.BARREL);
        display(24, 122, 9, "bag_coffee_raw");
    }
}
