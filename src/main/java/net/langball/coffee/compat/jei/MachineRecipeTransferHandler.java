package net.langball.coffee.compat.jei;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.menu.MachineGuiLayout;
import net.langball.coffee.menu.MachineMenu;
import net.langball.coffee.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Optional;
import java.util.function.BiPredicate;

public final class MachineRecipeTransferHandler<R> implements IRecipeTransferHandler<MachineMenu, R> {
    private final BiPredicate<MachineBlock.Kind, R> matches;
    private final RecipeType<R> recipeType;
    private final IRecipeTransferHandlerHelper helper;
    private final EnumMap<MachineBlock.Kind, IRecipeTransferHandler<MachineMenu, R>> delegates =
            new EnumMap<>(MachineBlock.Kind.class);

    public MachineRecipeTransferHandler(RecipeType<R> recipeType, IRecipeTransferHandlerHelper helper,
                                        BiPredicate<MachineBlock.Kind, R> matches, MachineBlock.Kind... kinds) {
        this.matches = matches;
        this.recipeType = recipeType;
        this.helper = helper;
        boolean supply = recipeType.equals(CoolantCategory.TYPE) || recipeType.equals(RecipeTypes.FUELING);
        for (var kind : kinds) {
            var layout = MachineGuiLayout.forKind(kind);
            int inputs = layout.soda() ? 2 : 1;
            delegates.put(kind, helper.createUnregisteredRecipeTransferHandler(helper.createBasicRecipeTransferInfo(
                    MachineMenu.class, ModMenus.MACHINE.get(), recipeType, supply ? inputs : 0, supply ? 1 : inputs,
                    layout.machineSlotCount(), 36)));
        }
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
    public RecipeType<R> getRecipeType() {
        return recipeType;
    }

    @Override
    public IRecipeTransferError transferRecipe(IRecipeTransferContext<R, MachineMenu> context,
                                               boolean doTransfer) {
        var delegate = delegates.get(context.getContainer().kind());
        if (delegate == null || !matches.test(context.getContainer().kind(), context.getRecipe())) {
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
    public IRecipeTransferError transferRecipe(MachineMenu menu, R recipe,
                                               IRecipeSlotsView recipeSlots, Player player,
                                               boolean maxTransfer, boolean doTransfer) {
        var delegate = delegates.get(menu.kind());
        if (delegate == null || !matches.test(menu.kind(), recipe)) {
            return wrongMachine();
        }
        return delegate.transferRecipe(menu, recipe, recipeSlots, player, maxTransfer, doTransfer);
    }
}
