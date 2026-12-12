package net.langball.coffee.recipe;

import com.google.gson.JsonObject;
import java.util.stream.Stream;
import net.langball.coffee.CoffeeWork;
import net.langball.coffee.item.CoffeeDrinkItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;

public final class FullDrinkIngredient extends AbstractIngredient {
    public static final ResourceLocation ID = new ResourceLocation(CoffeeWork.MODID, "full_drink");
    public static final IIngredientSerializer<FullDrinkIngredient> SERIALIZER = new IIngredientSerializer<>() {
        @Override
        public FullDrinkIngredient parse(FriendlyByteBuf buffer) {
            return new FullDrinkIngredient(buffer.readById(BuiltInRegistries.ITEM));
        }

        @Override
        public FullDrinkIngredient parse(JsonObject json) {
            return new FullDrinkIngredient(ShapedRecipe.itemFromJson(json));
        }

        @Override
        public void write(FriendlyByteBuf buffer, FullDrinkIngredient ingredient) {
            buffer.writeId(BuiltInRegistries.ITEM, ingredient.item);
        }
    };

    private final Item item;

    private FullDrinkIngredient(Item item) {
        super(Stream.of(new ItemValue(new ItemStack(item))));
        this.item = item;
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack != null && stack.is(item) && CoffeeDrinkItem.servingsUsed(stack) == 0;
    }

    @Override public boolean isSimple() { return false; }
    @Override public IIngredientSerializer<FullDrinkIngredient> getSerializer() { return SERIALIZER; }

    @Override
    public JsonObject toJson() {
        var json = new JsonObject();
        json.addProperty("type", ID.toString());
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(item).toString());
        return json;
    }
}
