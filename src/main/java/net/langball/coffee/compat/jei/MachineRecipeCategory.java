package net.langball.coffee.compat.jei;

import mezz.jei.api.gui.ITickTimer;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.langball.coffee.block.MachineBlock.Kind;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineIndicators;
import net.langball.coffee.menu.MachineGuiLayout;
import net.langball.coffee.recipe.MachineRecipe;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class MachineRecipeCategory implements IRecipeCategory<RecipeHolder<MachineRecipe>> {
    private final MachineGuiLayout layout;
    private final int x, y;
    private final Supplier<List<ITypedIngredient<?>>> supplies;
    private final IGuiHelper gui;
    private final Map<Integer, IDrawableAnimated> arrows = new HashMap<>();
    private final ITickTimer animation;
    private final ITickTimer cooling;

    private final Kind kind;
    private final RecipeType<RecipeHolder<MachineRecipe>> recipeType;
    private final IDrawable icon;
    private final IDrawableAnimated flame;

    public MachineRecipeCategory(Kind kind, RecipeType<RecipeHolder<MachineRecipe>> recipeType,
                                 IGuiHelper guiHelper, Supplier<List<ITypedIngredient<?>>> supplies) {
        this.kind = kind;
        this.recipeType = recipeType;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(
                ModBlocks.get(CoffeeWorkJeiPlugin.machineBlockId(kind)).get()));
        this.gui = guiHelper;
        this.supplies = supplies;
        layout = MachineGuiLayout.forKind(kind);
        // Crop out the title and player inventory, keeping the actual slot spacing.
        x = layout.soda() ? -3 : kind == Kind.COFFEE_MACHINE ? -33 : -40;
        y = kind == Kind.COFFEE_MACHINE ? -24 : -16;
        animation = gui.createTickTimer(140, 140, false);
        cooling = gui.createTickTimer(100, 14, true);
        flame = gui.createAnimatedRecipeFlame(100);
    }

    @Override
    public RecipeType<RecipeHolder<MachineRecipe>> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.coffeework.category." + kind.serializedName());
    }

    @Override
    public int getWidth() {
        return layout.soda() ? 138 : 112;
    }

    @Override
    public int getHeight() {
        return kind == Kind.COFFEE_MACHINE ? 38 : 54;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MachineRecipe> recipe, IFocusGroup focuses) {
        builder.addInputSlot(x + layout.inputX(), y + layout.inputY())
                .setStandardSlotBackground().addIngredients(recipe.value().ingredient());
        if (layout.soda()) {
            builder.addInputSlot(x + layout.secondaryX(), y + layout.secondaryY())
                    .setStandardSlotBackground().addItemStack(new ItemStack(ModItems.get("cup_glass").get()));
            builder.addSlot(RecipeIngredientRole.CATALYST, x + layout.waterX(), y + layout.waterY())
                    .setStandardSlotBackground().addItemStack(new ItemStack(Items.WATER_BUCKET));
        } else if (layout.hasFuelSlot()) {
            // Show valid supplies without transferring one fuel per craft or indexing every fuel as a recipe use.
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, x + layout.secondaryX(), y + layout.secondaryY())
                    .setStandardSlotBackground().addTypedIngredients(supplies.get());
        }
        builder.addOutputSlot(x + layout.outputX(), y + layout.outputY())
                .setOutputSlotBackground().addItemStack(recipe.value().result());
    }

    @Override
    public void draw(RecipeHolder<MachineRecipe> recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        MachineIndicators.draw(graphics, kind, x, y, animation.getValue(), cooling.getValue(), MachineBlockEntity.BUCKET);
        if (layout.hasFuelSlot() && kind != Kind.ICECREAM_MACHINE) {
            flame.draw(graphics, x + 56, y + 36);
        }
        int duration = Math.max(1, recipe.value().processingTime());
        arrows.computeIfAbsent(duration, gui::createAnimatedRecipeArrow)
                .draw(graphics, x + layout.progressX(), y + layout.progressY());
    }
}
