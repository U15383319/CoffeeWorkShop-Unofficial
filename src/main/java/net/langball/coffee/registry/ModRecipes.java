package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.recipe.MachineRecipe;
import net.langball.coffee.recipe.FullDrinkIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.EnumMap;
import java.util.Map;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, CoffeeWork.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, CoffeeWork.MODID);

    private static final Map<MachineBlock.Kind, DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>>> TYPE_BY_KIND =
            new EnumMap<>(MachineBlock.Kind.class);
    private static final Map<MachineBlock.Kind, DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MachineRecipe>>> SERIALIZER_BY_KIND =
            new EnumMap<>(MachineBlock.Kind.class);

    static {
        for (MachineBlock.Kind kind : MachineBlock.Kind.values()) {
            String name = kind.serializedName();
            TYPE_BY_KIND.put(kind, TYPES.register(name, () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return CoffeeWork.MODID + ':' + name;
                }
            }));
            SERIALIZER_BY_KIND.put(kind, SERIALIZERS.register(name, () -> new MachineRecipe.Serializer(kind)));
        }
    }

    private ModRecipes() {
    }

    public static void register(IEventBus bus) {
        DeferredRegister<IngredientType<?>> ingredients =
                DeferredRegister.create(NeoForgeRegistries.INGREDIENT_TYPES, CoffeeWork.MODID);
        ingredients.register("full_drink", () -> FullDrinkIngredient.TYPE);
        ingredients.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }

    public static DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>> type(MachineBlock.Kind kind) {
        return TYPE_BY_KIND.get(kind);
    }

    public static DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MachineRecipe>> serializer(MachineBlock.Kind kind) {
        return SERIALIZER_BY_KIND.get(kind);
    }
}
