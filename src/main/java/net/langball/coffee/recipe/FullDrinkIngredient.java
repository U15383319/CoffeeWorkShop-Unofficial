package net.langball.coffee.recipe;

import java.util.stream.Stream;
import net.langball.coffee.item.CoffeeDrinkItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/** Exclude partially consumed drinks without rejecting named or otherwise decorated cups. */
public record FullDrinkIngredient(Item item) implements ICustomIngredient {
    public static final IngredientType<FullDrinkIngredient> TYPE = new IngredientType<>(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").xmap(FullDrinkIngredient::new, FullDrinkIngredient::item));

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(item) && CoffeeDrinkItem.servingsUsed(stack) == 0;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(new ItemStack(item));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE;
    }
}
