package net.langball.coffee.clienttest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock.Kind;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;

@JeiPlugin
public final class JeiReview implements IModPlugin {
    private static final Minecraft MC = Minecraft.getInstance();
    private static IJeiRuntime runtime;
    private static int step;
    private static boolean supply;
    private static List<ItemStack> inputs;
    private static IJeiRuntime previous;

    @Override public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, "gallery_test");
    }

    @Override public void onRuntimeAvailable(IJeiRuntime jei) {
        runtime = jei;
    }

    private static RecipeType<?> type(String path) {
        return runtime.getRecipeManager().getRecipeType(ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, path)).orElseThrow();
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new IllegalStateException("JEI gallery test: " + msg);
    }

    static boolean review(MachineScreen screen, BlockPos pos, Path dir, String name) throws IOException {
        var menu = screen.getMenu();
        var gui = runtime.getGuiRuntime().getRecipesGui();
        String suffix = menu.kind() == Kind.ICECREAM_MACHINE ? "coolant" : "fuel";
        var wanted = !supply ? type(name) : suffix.equals("fuel") ? RecipeTypes.FUELING : type("coolant");
        int first = supply ? 1 : 0;
        if (++step == 1) {
            if (!gui.getSelectedRecipeCategory().orElseThrow().getRecipeType().equals(wanted)) {
                check(gui.setRecipeCategory(wanted), "missing tab " + wanted);
            }
        }
        if (step < 14) return false;
        var card = gui.getVisibleRecipeLayouts().getFirst();
        check(card.getRecipeCategory().getRecipeType().equals(wanted), "selected tab " + wanted);
        if (step == 14) {
            try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                image.writeToFile(dir.resolve(name + (supply ? "_" + suffix : "") + "_jei.png"));
            }
            inputs = card.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT).stream()
                    .map(slot -> slot.getItemStacks().findFirst().orElseThrow().copyWithCount(1)).toList();
            check(inputs.size() == (!supply && menu.layout().soda() ? 2 : 1), "input count " + wanted);
            var server = MC.getSingleplayerServer();
            var uuid = MC.player.getUUID();
            server.execute(() -> {
                var machine = (MachineBlockEntity) server.overworld().getBlockEntity(pos);
                for (int i = 0; i < machine.items().getSlots(); i++) machine.items().setStackInSlot(i, ItemStack.EMPTY);
                var inventory = server.getPlayerList().getPlayer(uuid).getInventory();
                inventory.clearContent();
                for (int i = 0; i < inputs.size(); i++) inventory.setItem(i, inputs.get(i).copy());
            });
        }
        if (step == 25) {
            var error = runtime.getRecipeTransferManager().transferRecipe(screen, card, MC.player, true, true);
            check(error.isEmpty(), "transfer " + wanted + " " + error);
        }
        if (step < 38) return false;
        for (int i = 0; i < inputs.size(); i++) {
            check(menu.getSlot(first + i).getItem().is(inputs.get(i).getItem()), "target " + wanted + " " + menu.getSlot(first+i).getItem());
        }
        CoffeeWork.LOGGER.info("Verified transfer {} into {} slot {}", wanted, name, first);
        step = 0;
        supply = !supply && menu.layout().hasFuelSlot();
        return !supply;
    }

    static void reload(MinecraftServer server) throws IOException {
        previous = runtime;
        var pack = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("gallery_coolants");
        var map = pack.resolve("data/coffeework/data_maps/item/coolant_ticks.json");
        Files.createDirectories(map.getParent());
        Files.writeString(pack.resolve("pack.mcmeta"), """
                {"pack":{"pack_format":48,"description":"Gallery test"}}
                """);
        Files.writeString(map, """
                {"replace":true,"values":{"minecraft:snow_block":140}}
                """);
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload"));
    }

    static boolean reloaded() {
        if (runtime == previous) return false;
        for (String path : List.of("coolant", "icecream_machine")) {
            var slot = firstCard(type(path)).getRecipeSlotsView().getSlotViews(
                    path.equals("coolant") ? RecipeIngredientRole.INPUT : RecipeIngredientRole.RENDER_ONLY).getFirst();
            var stacks = slot.getItemStacks().toList();
            check(stacks.size() == 1 && stacks.getFirst().is(Items.SNOW_BLOCK), "reload " + path + " " + stacks);
        }
        CoffeeWork.LOGGER.info("Verified JEI coolant page and rotation after data reload");
        return true;
    }

    private static <R> mezz.jei.api.gui.IRecipeLayoutDrawable<R> firstCard(RecipeType<R> type) {
        var manager = runtime.getRecipeManager();
        var recipe = manager.createRecipeLookup(type).get().findFirst().orElseThrow();
        return manager.createRecipeLayoutDrawableOrShowError(manager.getRecipeCategory(type), recipe,
                runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup());
    }
}
