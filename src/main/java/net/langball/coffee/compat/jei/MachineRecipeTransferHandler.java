package net.langball.coffee.compat.jei;

import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.menu.MachineGuiLayout;
import net.langball.coffee.menu.MachineMenu;
import net.langball.coffee.recipe.MachineRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.langball.coffee.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class MachineRecipeTransferHandler implements IRecipeTransferHandler<MachineMenu, RecipeHolder<MachineRecipe>> {
    private static final int RECIPE_SLOT_START = 0;
    private static final int RECIPE_SLOT_COUNT = 1;
    private static final int INVENTORY_SLOT_COUNT = 36;

    private final MachineBlock.Kind kind;
    private final RecipeType<RecipeHolder<MachineRecipe>> recipeType;
    private final IRecipeTransferHandlerHelper helper;
    private final IRecipeTransferHandler<MachineMenu, RecipeHolder<MachineRecipe>> delegate;

    public MachineRecipeTransferHandler(MachineBlock.Kind kind, RecipeType<RecipeHolder<MachineRecipe>> recipeType,
                                        IRecipeTransferHandlerHelper helper) {
        this.kind = kind;
        this.recipeType = recipeType;
        this.helper = helper;
        this.delegate = helper.createUnregisteredRecipeTransferHandler(
                helper.createBasicRecipeTransferInfo(
                        MachineMenu.class,
                        ModMenus.MACHINE.get(),
                        recipeType,
                        RECIPE_SLOT_START,
                        RECIPE_SLOT_COUNT,
                        MachineGuiLayout.forKind(kind).machineSlotCount(),
                        INVENTORY_SLOT_COUNT));
    }

    @Override
    public Class<? extends MachineMenu> getContainerClass() {
        return MachineMenu.class;
    }

    @Override
    public Optional<MenuType<MachineMenu>> getMenuType() {
        return Optional.of(ModMenus.MACHINE.get());
    }

    @Override
    public RecipeType<RecipeHolder<MachineRecipe>> getRecipeType() {
        return recipeType;
    }

    @Override
    public IRecipeTransferError transferRecipe(IRecipeTransferContext<RecipeHolder<MachineRecipe>, MachineMenu> context,
                                               boolean doTransfer) {
        if (context.getContainer().kind() != kind || context.getRecipe().value().kind() != kind) {
            return wrongMachine();
        }
        return delegate.transferRecipe(context, doTransfer);
    }

    private IRecipeTransferError wrongMachine() {
        return helper.createUserErrorWithTooltip(Component.translatable("jei.coffeework.transfer.wrong_machine"));
    }

    // JEI 19 still requires the legacy overload.
    @SuppressWarnings("removal")
    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(MachineMenu menu, RecipeHolder<MachineRecipe> recipe,
                                               IRecipeSlotsView recipeSlots, Player player,
                                               boolean maxTransfer, boolean doTransfer) {
        if (menu.kind() != kind || recipe.value().kind() != kind) {
            return wrongMachine();
        }
        return delegate.transferRecipe(menu, recipe, recipeSlots, player, maxTransfer, doTransfer);
    }
}
