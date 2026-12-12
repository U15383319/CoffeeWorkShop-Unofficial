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
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ForgeHooksClient;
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
        return new ResourceLocation(CoffeeWork.MODID, "gallery_test");
    }

    @Override public void onRuntimeAvailable(IJeiRuntime jei) {
        runtime = jei;
    }

    private static RecipeType<?> type(String path) {
        return runtime.getRecipeManager().getRecipeType(new ResourceLocation(CoffeeWork.MODID, path)).orElseThrow();
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new IllegalStateException("JEI client test: " + msg);
    }

    static boolean review(MachineScreen screen, BlockPos pos, Path dir, String name) throws IOException {
        var menu = screen.getMenu();
        var gui = runtime.getRecipesGui();
        String suffix = menu.kind().usesCoolant() ? "coolant" : "fuel";
        var wanted = !supply ? type(name) : suffix.equals("fuel") ? RecipeTypes.FUELING : type("coolant");
        int first = supply ? menu.layout().machineSlotCount() - 2 : 0;
        if (++step == 1) {
            if (supply) {
                gui.showTypes(List.of(wanted));
            } else {
                double x = screen.getGuiLeft() + menu.layout().progressX() + 10;
                double y = screen.getGuiTop() + menu.layout().progressY() + 8;
                if (!ForgeHooksClient.onScreenMouseClickedPre(screen, x, y, 0)) {
                    ForgeHooksClient.onScreenMouseClickedPost(screen, x, y, 0, screen.mouseClicked(x, y, 0));
                }
                if (MC.screen == screen && !ForgeHooksClient.onScreenMouseReleasedPre(screen, x, y, 0)) {
                    ForgeHooksClient.onScreenMouseReleasedPost(screen, x, y, 0, screen.mouseReleased(x, y, 0));
                }
            }
        }
        if (step < 6) return false;
        check(MC.screen != null && MC.screen.getClass().getName().startsWith("mezz.jei."), "open " + wanted);
        // JEI 15 may sort fuel or coolant first and does not expose a tab selection API.
        if (step == 6 && !supply && menu.layout().hasFuelSlot()) {
            gui.showTypes(List.of(wanted));
        }
        if (step != 14 && step != 25 && step < 38) return false;
        if (step == 14) {
            try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                image.writeToFile(dir.resolve(name + (supply ? "_" + suffix : "") + "_jei.png"));
            }
            inputs = firstCard(wanted).getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT).stream()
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
            transfer(menu, firstCard(wanted));
        }
        if (step < 38) return false;
        for (int i = 0; i < inputs.size(); i++) {
            check(menu.getSlot(first + i).getItem().is(inputs.get(i).getItem()), "target " + wanted + " " + menu.getSlot(first+i).getItem());
        }
        CoffeeWork.LOGGER.info("Verified transfer {} into {} slot {}", wanted, name, first);
        MC.screen.onClose();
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
                {"pack":{"pack_format":15,"description":"Gallery test"}}
                """);
        Files.writeString(map, """
                {"replace":true,"values":{"minecraft:snow_block":140}}
                """);
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload"));
    }

    static boolean reloaded() {
        if (runtime == previous) return false;
        for (String path : List.of("coolant", "icecream_machine", "soda_machine")) {
            var slot = firstCard(type(path)).getRecipeSlotsView().getSlotViews(
                    path.equals("coolant") ? RecipeIngredientRole.INPUT : RecipeIngredientRole.RENDER_ONLY).get(0);
            var stacks = slot.getItemStacks().toList();
            check(stacks.size() == 1 && stacks.get(0).is(Items.SNOW_BLOCK), "reload " + path + " " + stacks);
        }
        CoffeeWork.LOGGER.info("Verified JEI coolant page and rotation after data reload");
        return true;
    }

    private static <R> void transfer(net.langball.coffee.menu.MachineMenu menu, mezz.jei.api.gui.IRecipeLayoutDrawable<R> card) {
        var handler = runtime.getRecipeTransferManager().getRecipeTransferHandler(menu, card.getRecipeCategory()).orElseThrow();
        var error = handler.transferRecipe(menu, card.getRecipe(), card.getRecipeSlotsView(), MC.player, true, true);
        check(error == null, "transfer " + card.getRecipeCategory().getRecipeType() + " " + error);
    }

    private static <R> mezz.jei.api.gui.IRecipeLayoutDrawable<R> firstCard(RecipeType<R> type) {
        var manager = runtime.getRecipeManager();
        var recipe = manager.createRecipeLookup(type).get().findFirst().orElseThrow();
        return manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe,
                runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup()).orElseThrow();
    }
}
