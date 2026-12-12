package net.langball.coffee.client.screen;

import net.langball.coffee.block.MachineBlock.Kind;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import static net.langball.coffee.client.screen.MachineIndicators.*;

public final class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation PANEL = ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final ResourceLocation PROGRESS = ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
    private static final ResourceLocation FIRE = ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        var layout = menu.layout();
        int x = leftPos, y = topPos;
        g.blit(PANEL, x, y, 0, 0, imageWidth, imageHeight);
        int progress = menu.progressPixels(layout.progressWidth());
        if (!layout.hasFuelSlot()) {
            // Reuse blank panel and slot tiles from the active resource pack.
            g.blit(PANEL, x + 55, y + 16, 8, 16, 20, 54);
            drawSlot(g, layout.inputX(), layout.inputY());
        }
        if (layout.soda()) {
            drawSlot(g, layout.secondaryX(), layout.secondaryY());
            drawSlot(g, layout.waterX(), layout.waterY());
        } else if (menu.kind() == Kind.ICECREAM_MACHINE) {
            g.blit(PANEL, x + 55, y + 35, 8, 35, 18, 16);
        } else if (layout.hasFuelSlot()) {
            int burn = menu.burnPixels(14);
            if (burn > 0) g.blitSprite(FIRE, 14, 14, 0, 14 - burn, x + 56, y + 50 - burn, 14, burn);
        }
        MachineIndicators.draw(g, menu.kind(), x, y, menu.processingTicks(), menu.burnPixels(14), menu.waterAmount());
        if (progress > 0) g.blitSprite(PROGRESS, layout.progressWidth(), layout.progressHeight(), 0, 0,
                x + layout.progressX(), y + layout.progressY(), progress, layout.progressHeight());
    }

    private void drawSlot(GuiGraphics g, int x, int y) {
        g.blit(PANEL, leftPos + x - 1, topPos + y - 1, 55, 16, 18, 18);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (menu.layout().soda() && isHovering(TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.coffeework.water", menu.waterAmount(),
                    MachineBlockEntity.BUCKET), mouseX, mouseY);
        }
    }
}
