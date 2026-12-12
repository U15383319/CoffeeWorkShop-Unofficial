package net.langball.coffee.client.screen;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock.Kind;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** Machine coordinates are relative to the panel origin, also on a cropped recipe card. */
public final class MachineIndicators {
    private MachineIndicators() {}

    private static final ResourceLocation BUBBLES = ResourceLocation.withDefaultNamespace("container/brewing_stand/bubbles");
    private static final int[] BUBBLE_HEIGHTS = {0, 6, 11, 16, 20, 24, 29};
    static final int TANK_X = 27, TANK_Y = 18, TANK_WIDTH = 12, TANK_HEIGHT = 50;

    private static ResourceLocation sprite(String name) {
        return ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, "machine/" + name);
    }

    public static void draw(GuiGraphics g, Kind kind, int x, int y, int ticks, int cooling, int water) {
        switch (kind) {
            case SODA_MACHINE -> {
                drawTank(g, x + TANK_X, y + TANK_Y, water);
                int height = BUBBLE_HEIGHTS[ticks / 2 % BUBBLE_HEIGHTS.length];
                if (height > 0) g.blitSprite(BUBBLES, 12, 29, 0, 29 - height, x + 41, y + 57 - height, 12, height);
            }
            case COFFEE_MACHINE -> drawCoffeeDrop(g, x + 61, y + 36, ticks);
            case ICECREAM_MACHINE -> {
                g.blitSprite(sprite("snow"), x + 56, y + 36, 14, 14);
                if (cooling > 0) g.blitSprite(sprite("snow_active"), 14, 14, 0, 14 - cooling,
                        x + 56, y + 50 - cooling, 14, cooling);
            }
        }
    }

    private static void drawTank(GuiGraphics g, int x, int y, int amount) {
        int width = TANK_WIDTH - 2, height = TANK_HEIGHT - 2;
        g.fill(x, y, x + TANK_WIDTH, y + TANK_HEIGHT, 0xFFFFFFFF);
        g.fill(x, y, x + width + 1, y + height + 1, 0xFF373737);
        x++;
        y++;
        g.fill(x, y, x + width, y + height, 0xFF8B8B8B);
        int filled = height * amount / MachineBlockEntity.BUCKET;
        if (filled > 0) {
            var water = IClientFluidTypeExtensions.of(Fluids.WATER);
            var texture = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(water.getStillTexture());
            int tint = water.getTintColor();
            // Scissor coordinates in 1.21.1 are absolute, including inside a translated JEI card.
            var origin = g.pose().last().pose().transformPosition(x, y, 0, new org.joml.Vector3f());
            int left = Math.round(origin.x), top = Math.round(origin.y);
            g.enableScissor(left, top + height - filled, left + width, top + height);
            for (int row = 0; row < height; row += 16) {
                g.blit(x, y + row, 0, 16, 16, texture, (tint >> 16 & 255) / 255F,
                        (tint >> 8 & 255) / 255F, (tint & 255) / 255F, 1F);
            }
            g.disableScissor();
            g.fill(x, y + height - filled, x + width, y + height - filled + 1, 0x70FFFFFF);
        }
        // Keep the graduations visible even when the tank is empty.
        for (int n = 1; n < 8; n++) {
            int line = y + n * height / 8;
            int length = n == 4 ? 5 : 3;
            g.fill(x, line, x + length, line + 1, 0xCCFFFFFF);
            g.fill(x, line + 1, x + length, line + 2, 0x66000000);
        }
    }

    private static void drawCoffeeDrop(GuiGraphics g, int x, int y, int ticks) {
        int phase = ticks % 20;
        int fill = ticks == 0 ? 0 : Math.min(14, phase + 1);
        if (fill < 14) g.blitSprite(sprite("drop"), x, y, 14, 14);
        if (fill > 0) g.blitSprite(sprite("drop_active"), 14, 14, 0, 14 - fill, x, y + 14 - fill, 14, fill);
    }
}
