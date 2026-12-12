package net.langball.coffee.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.langball.coffee.CoffeeConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class MachineRecipe implements Recipe<SingleRecipeInput> {
    private final MachineBlock.Kind kind;
    private final Ingredient ingredient;
    private final ItemStack result;
    private final int processingTime;
    private final float experience;

    public MachineRecipe(MachineBlock.Kind kind, Ingredient ingredient,
                        ItemStack result, int processingTime, float experience) {
        this.kind = kind;
        this.ingredient = ingredient;
        this.result = result;
        this.processingTime = processingTime;
        this.experience = experience;
    }

    @Override
    public boolean matches(SingleRecipeInput container, net.minecraft.world.level.Level level) {
        return ingredient.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(SingleRecipeInput container, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.serializer(kind).get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.type(kind).get();
    }

    public int processingTime() {
        return processingTime;
    }

    public MachineBlock.Kind kind() {
        return kind;
    }

    public Ingredient ingredient() {
        return ingredient;
    }

    public ItemStack result() {
        return result.copy();
    }

    public float experience() {
        return experience;
    }

    public static final class Serializer implements RecipeSerializer<MachineRecipe> {
        private final MapCodec<MachineRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec;

        public Serializer(MachineBlock.Kind kind) {
            codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(MachineRecipe::ingredient),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MachineRecipe::result),
                    Codec.INT.optionalFieldOf("processing_time").forGetter(r -> java.util.Optional.of(r.processingTime())),
                    Codec.FLOAT.optionalFieldOf("experience", 0F).forGetter(MachineRecipe::experience)
            ).apply(instance, (input, output, time, xp) ->
                    new MachineRecipe(kind, input, output, time.orElseGet(CoffeeConfig.MACHINE_TIME::get), xp)));
            streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, MachineRecipe::ingredient,
                    ItemStack.STREAM_CODEC, MachineRecipe::result,
                    ByteBufCodecs.VAR_INT, MachineRecipe::processingTime,
                    ByteBufCodecs.FLOAT, MachineRecipe::experience,
                    (input, output, time, xp) -> new MachineRecipe(kind, input, output, time, xp));
        }

        @Override
        public MapCodec<MachineRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
