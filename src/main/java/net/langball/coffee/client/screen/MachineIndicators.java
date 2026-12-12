package net.langball.coffee.client.screen;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock.Kind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Machine coordinates are relative to the panel origin, also on a cropped recipe card. */
public final class MachineIndicators {
    private MachineIndicators() {}

    private static final ResourceLocation BUBBLES = new ResourceLocation("textures/gui/container/brewing_stand.png");
    private static final int[] BUBBLE_HEIGHTS = {0, 6, 11, 16, 20, 24, 29};

    private static ResourceLocation sprite(String name) {
        return new ResourceLocation(CoffeeWork.MODID, "textures/gui/sprites/machine/" + name + ".png");
    }

    public static void draw(GuiGraphics g, Kind kind, int x, int y, int ticks, int cooling) {
        switch (kind) {
            case COFFEE_MACHINE -> drawCoffeeDrop(g, x + 61, y + 36, ticks);
            case ICECREAM_MACHINE, SODA_MACHINE -> {
                if (kind == Kind.SODA_MACHINE) {
                    int height = BUBBLE_HEIGHTS[ticks / 2 % BUBBLE_HEIGHTS.length];
                    if (height > 0) g.blit(BUBBLES, x + 40, y + 57 - height, 185, 29 - height, 12, height);
                }
                g.blit(sprite("snow"), x + 56, y + 36, 0, 0, 14, 14, 14, 14);
                if (cooling > 0) g.blit(sprite("snow_active"), x + 56, y + 50 - cooling, 0, 14 - cooling, 14, cooling, 14, 14);
            }
        }
    }

    private static void drawCoffeeDrop(GuiGraphics g, int x, int y, int ticks) {
        int phase = ticks % 20;
        int fill = ticks == 0 ? 0 : Math.min(14, phase + 1);
        if (fill < 14) g.blit(sprite("drop"), x, y, 0, 0, 14, 14, 14, 14);
        if (fill > 0) g.blit(sprite("drop_active"), x, y + 14 - fill, 0, 14 - fill, 14, fill, 14, 14);
    }
}
