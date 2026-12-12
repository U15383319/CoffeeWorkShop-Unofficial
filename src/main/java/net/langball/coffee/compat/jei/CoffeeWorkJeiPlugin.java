package net.langball.coffee.compat.jei;

import com.google.common.base.Suppliers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineScreen;
import net.langball.coffee.menu.MachineGuiLayout;
import net.langball.coffee.recipe.MachineRecipe;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@JeiPlugin
public final class CoffeeWorkJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, "jei_plugin");
    private static final Map<MachineBlock.Kind, RecipeType<RecipeHolder<MachineRecipe>>> RECIPE_TYPES =
            new EnumMap<>(MachineBlock.Kind.class);

    static {
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            RECIPE_TYPES.put(kind, RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, kind.serializedName())));
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        // JEI rebuilds categories on recipe sync. Keep typed stacks local to that registration.
        var manager = registration.getJeiHelpers().getIngredientManager();
        var fuels = Suppliers.memoize(() -> manager.getAllTypedIngredients(VanillaTypes.ITEM_STACK).stream()
                .filter(i -> MachineBlockEntity.fuelDuration(MachineBlock.Kind.OVEN, i.getIngredient()) > 0)
                .<ITypedIngredient<?>>map(i -> i).toList());
        var coolants = Suppliers.memoize(() -> CoolantCategory.current().stream()
                .map(c -> manager.createTypedIngredient(VanillaTypes.ITEM_STACK, c.item().getDefaultInstance(), false))
                .<ITypedIngredient<?>>flatMap(Optional::stream).toList());
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            registration.addRecipeCategories(new MachineRecipeCategory(kind, recipeType(kind), guiHelper,
                    kind == MachineBlock.Kind.ICECREAM_MACHINE ? coolants : fuels));
        }
        registration.addRecipeCategories(new CoolantCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            CoffeeWork.LOGGER.warn("JEI requested Coffee Workshop recipes before a client world was available");
            return;
        }
        registration.addRecipes(CoolantCategory.TYPE, CoolantCategory.current());
        int recipeCount = 0;
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            List<RecipeHolder<MachineRecipe>> recipes = level.getRecipeManager()
                    .getAllRecipesFor(ModRecipes.type(kind).get());
            registration.addRecipes(recipeType(kind), recipes);
            recipeCount += recipes.size();
        }
        CoffeeWork.LOGGER.info("Registered {} machine recipes with JEI", recipeCount);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            registration.addRecipeCatalyst(ModBlocks.get(machineBlockId(kind)).get(), pages(kind));
        }
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            RecipeType<RecipeHolder<MachineRecipe>> recipeType = recipeType(kind);
            registration.addRecipeTransferHandler(
                    new MachineRecipeTransferHandler<>(recipeType, registration.getTransferHelper(), kind, 0,
                            kind == MachineBlock.Kind.SODA_MACHINE ? 2 : 1, (k, r) -> k == kind && r.value().kind() == k),
                    recipeType);
        }
        // All three heated machines share the oven slot layout and vanilla fuel category.
        registration.addRecipeTransferHandler(new MachineRecipeTransferHandler<>(RecipeTypes.FUELING,
                registration.getTransferHelper(), MachineBlock.Kind.OVEN, 1, 1,
                (k, r) -> k != MachineBlock.Kind.ICECREAM_MACHINE && MachineGuiLayout.forKind(k).hasFuelSlot()),
                RecipeTypes.FUELING);
        registration.addRecipeTransferHandler(new MachineRecipeTransferHandler<>(CoolantCategory.TYPE,
                registration.getTransferHelper(), MachineBlock.Kind.ICECREAM_MACHINE, 1, 1,
                (k, r) -> k == MachineBlock.Kind.ICECREAM_MACHINE), CoolantCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(
                    MachineScreen screen, double mouseX, double mouseY) {
                MachineBlock.Kind kind = screen.getMenu().kind();
                MachineGuiLayout layout = MachineGuiLayout.forKind(kind);
                return List.of(IGuiClickableArea.createBasic(
                        layout.progressX(), layout.progressY(),
                        layout.progressWidth(), layout.progressHeight(), pages(kind)));
            }
        });
    }

    private static RecipeType<?>[] pages(MachineBlock.Kind kind) {
        return switch (kind) {
            case GRINDER, ROLLER, OVEN -> new RecipeType<?>[]{recipeType(kind), RecipeTypes.FUELING};
            case ICECREAM_MACHINE -> new RecipeType<?>[]{recipeType(kind), CoolantCategory.TYPE};
            case COFFEE_MACHINE, SODA_MACHINE -> new RecipeType<?>[]{recipeType(kind)};
        };
    }

    static RecipeType<RecipeHolder<MachineRecipe>> recipeType(MachineBlock.Kind kind) {
        return RECIPE_TYPES.get(kind);
    }

    static String machineBlockId(MachineBlock.Kind kind) {
        return switch (kind) {
            case GRINDER -> "grinder_off";
            case COFFEE_MACHINE -> "coffeemachine_off";
            case ICECREAM_MACHINE -> "icecreammachine_off";
            case ROLLER -> "roller_off";
            case OVEN -> "oven_off";
            case SODA_MACHINE -> "soda_machine_bottom";
        };
    }
}
