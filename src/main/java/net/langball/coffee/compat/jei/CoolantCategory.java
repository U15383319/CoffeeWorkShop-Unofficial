package net.langball.coffee.compat.jei;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.entity.MachinePorts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

final class CoolantCategory implements IRecipeCategory<CoolantCategory.Coolant> {
    static final RecipeType<Coolant> TYPE = RecipeType.create(CoffeeWork.MODID, "coolant", Coolant.class);
    record Coolant(Item item, int ticks) {}

    private final IDrawable snow;

    CoolantCategory(IGuiHelper gui) {
        snow = gui.createDrawableSprite(ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, "machine/snow_active"), 14, 14);
    }

    static List<Coolant> current() {
        return BuiltInRegistries.ITEM.getDataMap(MachinePorts.COOLANT_TICKS).entrySet().stream()
                .map(e -> new Coolant(BuiltInRegistries.ITEM.get(e.getKey()), e.getValue()))
                .filter(c -> c.item() != null && !c.item().getDefaultInstance().isEmpty())
                .sorted(Comparator.comparingInt(Coolant::ticks).thenComparing(c -> BuiltInRegistries.ITEM.getKey(c.item())))
                .toList();
    }

    @Override public RecipeType<Coolant> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.coffeework.category.coolant"); }
    @Override public IDrawable getIcon() { return snow; }
    @Override public int getWidth() { return 152; }
    @Override public int getHeight() { return 34; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Coolant coolant, IFocusGroup focuses) {
        builder.addInputSlot(1, 17).setStandardSlotBackground().addItemStack(coolant.item().getDefaultInstance());
    }

    @Override
    public void draw(Coolant coolant, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        snow.draw(graphics, 2, 1);
        var font = Minecraft.getInstance().font;
        String seconds = BigDecimal.valueOf(coolant.ticks() * 5L, 2).stripTrailingZeros().toPlainString();
        var label = Component.translatable("jei.coffeework.cooling_time", seconds);
        graphics.drawString(font, label, (getWidth() + 18 - font.width(label)) / 2, 13, 0xFF555555, false);
    }
}
