package net.langball.coffee.clienttest;

import net.neoforged.neoforge.client.ClientHooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineScreen;
import net.langball.coffee.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = CoffeeWork.MODID, value = Dist.CLIENT)
public final class GalleryClient {
    private record Shot(String name, double x, double feet, double z, float yaw, float pitch, int fov) {}
    private static final Shot[] SHOTS = {
        new Shot("01-coffee-bar", 8.5, 123.25, -1.5, 0, 12, 46),
        new Shot("02-cakes-and-coffee", 5.1, 122.4, 4.7, -45, 21, 37),
        new Shot("03-coffee-garden", 26.8, 122.0, 2.7, 24, 16, 52)
    };
    private static int ticks, stage = -2, since;
    private static boolean capturedFullTank;
    private static boolean capturedDrop;
    private static int emptyStage = -1;
    private static int finishedAt;
    private static int jeiAt;
    private static String jeiName;
    private static MachineScreen machineScreen;
    private static int hoverAt;
    private static boolean hovered;
    private static boolean reloadStarted;

    @SubscribeEvent
    public static void hoverTank(net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre event) {
        if (hoverAt == 0 || !(event.getScreen() instanceof MachineScreen screen)) return;
        event.setCanceled(true);
        screen.render(event.getGuiGraphics(), screen.getGuiLeft() + 32, screen.getGuiTop() + 35, event.getPartialTick());
    }
    private static CompletableFuture<Void> task = CompletableFuture.completedFuture(null);
    private static final Minecraft MC = Minecraft.getInstance();

    private static void next() {
        stage++;
        since = ticks;
        CoffeeWork.LOGGER.info("Gallery step {}", stage);
    }

    private static void check(boolean valid, String reason) {
        if (!valid) throw new IllegalStateException("Gallery test failed: " + reason);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws IOException {
        String output = System.getProperty("coffeework.gallery");
        if (output == null || stage > GallerySet.MACHINES.length + SHOTS.length) return;
        ticks++;
        check(ticks - since < 2400, "timeout at step " + stage + " on " + MC.screen);
        if (stage == -2) {
            if (!(MC.screen instanceof TitleScreen) || MC.getOverlay() != null) return;
            next();
            MC.options.hideGui = true;
            var rules = new GameRules();
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, null);
            var settings = new LevelSettings("Coffee Workshop Gallery", GameType.CREATIVE, false,
                    Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
            MC.createWorldOpenFlows().createFreshLevel("gallery-" + UUID.randomUUID(), settings,
                    new WorldOptions(120121L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions(), MC.screen);
            return;
        }
        if (!task.isDone()) return;
        task.join();
        var server = MC.getSingleplayerServer();
        if (server == null || MC.player == null || MC.level == null || MC.getOverlay() != null) return;
        UUID id = MC.player.getUUID();
        if (stage == -1) {
            if (MC.screen != null) return;
            var missing = MC.getModelManager().getMissingModel();
            ModItems.ENTRIES.forEach((name, item) -> check(
                    MC.getItemRenderer().getItemModelShaper().getItemModel(new ItemStack(item.get())) != missing,
                    "Missing item model " + name));
            net.langball.coffee.registry.ModBlocks.ENTRIES.forEach((name, block) -> {
                for (var state : block.get().getStateDefinition().getPossibleStates()) {
                    check(MC.getBlockRenderer().getBlockModel(state) != missing, "Missing model " + state);
                }
            });
            CoffeeWork.LOGGER.info("Gallery verified item and block models");
            task = server.submit(() -> {
                var level = server.overworld();
                level.setDayTime(3800);
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                player.teleportTo(server.overworld(), 8.5, 121, 9, 0, 0);
                new GallerySet(level);
            });
            next();
            return;
        }
        int age = ticks - since;
        if (stage < GallerySet.MACHINES.length) {
            int index = stage;
            var pos = GallerySet.machine(index);
            if (age < 15 || !(MC.level.getBlockEntity(pos) instanceof MachineBlockEntity)) return;
            if (jeiAt > 0) {
                if (ticks - jeiAt < 25) return;
                check(MC.screen != null && MC.screen.getClass().getName().startsWith("mezz.jei."), "JEI " + jeiName);
                if (!JeiReview.review(machineScreen, pos, Path.of(output, "machines"), jeiName)) return;
                CoffeeWork.LOGGER.info("Gallery verified JEI {}", jeiName);
                MC.screen.onClose();
                jeiAt = 0;
                MC.player.closeContainer();
                next();
                return;
            }
            if (MC.screen == null) {
                if (age % 40 != 15) return;
                task = server.submit(() -> {
                    var machine = (MachineBlockEntity) server.overworld().getBlockEntity(pos);
                    if (index == 1) machine.items().setStackInSlot(0, new ItemStack(ModItems.get("coffee_powder").get()));
                    server.getPlayerList().getPlayer(id).openMenu(machine, pos);
                });
                return;
            }
            check(MC.screen instanceof MachineScreen, "wrong machine screen " + MC.screen);
            var menu = ((MachineScreen) MC.screen).getMenu();
            check(menu.kind() == MachineBlock.Kind.fromBlockId(GallerySet.MACHINES[index]), "machine kind");
            check(menu.slots.size() == (index == 1 ? 38 : index == 5 ? 40 : 39), "slot count");
            check(!menu.getSlot(menu.layout().machineSlotCount()-1).mayPlace(new ItemStack(ModItems.get("cup").get())), "output slot");
            if (age < 30) return;
            if ((index == 2 || index == 5) && emptyStage != stage) {
                for (int slot = 0; slot < menu.layout().machineSlotCount(); slot++) {
                    check(!menu.getSlot(slot).hasItem(), "expected empty machine slot " + slot);
                }
                check(menu.waterAmount() == 0 && menu.burnPixels(14) == 0, "expected idle machine");
                Path emptyDir = Files.createDirectories(Path.of(output, "machines"));
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    image.writeToFile(emptyDir.resolve(menu.kind().serializedName() + "_empty.png"));
                }
                emptyStage = stage;
                task = server.submit(() -> {
                    var machine = (MachineBlockEntity) server.overworld().getBlockEntity(pos);
                    if (index == 2) {
                        machine.items().setStackInSlot(0, new ItemStack(ModItems.get("cream_apple").get()));
                        machine.items().setStackInSlot(1, new ItemStack(net.minecraft.world.item.Items.ICE, 4));
                    }
                    if (index == 5) {
                        machine.items().setStackInSlot(0, new ItemStack(ModItems.get("soda").get(), 8));
                        machine.items().setStackInSlot(1, new ItemStack(ModItems.get("cup_glass").get(), 8));
                        machine.items().setStackInSlot(3, new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
                    }
                });
                return;
            }
            if (index == 1 && !capturedDrop && menu.processingTicks() % 20 >= 5 && menu.processingTicks() % 20 <= 8) {
                Path frames = Files.createDirectories(Path.of(output, "machines"));
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    image.writeToFile(frames.resolve("coffee_machine_filling.png"));
                }
                capturedDrop = true;
            }
            if (index == 1 || index == 2 || (index == 5 && !capturedFullTank)) {
                if (menu.progressPixels(100) < 45) return;
                check(menu.processingTicks() > 0, "active machine animation");
                if (index == 1 && (!capturedDrop || menu.processingTicks() % 20 < 17)) return;
                if (index == 5 && menu.processingTicks() % 14 < 10) return;
            }
            if (index == 5) {
                if (capturedFullTank && (menu.waterAmount() == 1000 || menu.processingTicks() > 0)) return;
                check(menu.waterAmount() == (capturedFullTank ? 875 : 1000), "tank sync");
                if (capturedFullTank) {
                    check(menu.getSlot(3).getItem().is(ModItems.get("soda_drink").get()), "missing soda output");
                    // A client tick can receive inventory updates before the next frame is rendered.
                    if (finishedAt == 0) finishedAt = ticks;
                    if (ticks - finishedAt < 8) return;
                }
                check(menu.getSlot(2).getItem().is(net.minecraft.world.item.Items.BUCKET), "refill container");
            }
            Path dir = Files.createDirectories(Path.of(output, "machines"));
            if (index == 5 && capturedFullTank && !hovered) {
                if (hoverAt == 0) hoverAt = ticks;
                if (ticks - hoverAt < 8) return;
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    image.writeToFile(dir.resolve("soda_tank_hover.png"));
                }
                hovered = true;
                hoverAt = 0;
                finishedAt = ticks;
                return;
            }
            try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                String suffix = index == 5 && capturedFullTank ? "_finished.png" : ".png";
                image.writeToFile(dir.resolve(menu.kind().serializedName() + suffix));
            }
            if (index == 5 && !capturedFullTank) {
                capturedFullTank = true;
                return;
            }
            CoffeeWork.LOGGER.info("Gallery verified {} screen, {} slots", menu.kind(), menu.slots.size());
            if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                var screen = (MachineScreen) MC.screen;
                double x = screen.getGuiLeft() + menu.layout().progressX() + 10;
                double y = screen.getGuiTop() + menu.layout().progressY() + 8;
                machineScreen = screen;
                jeiAt = ticks;
                jeiName = menu.kind().serializedName();
                if (!ClientHooks.onScreenMouseClickedPre(screen, x, y, 0)) {
                    ClientHooks.onScreenMouseClickedPost(screen, x, y, 0, screen.mouseClicked(x, y, 0));
                }
                if (MC.screen == screen && !ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0)) {
                    ClientHooks.onScreenMouseReleasedPost(screen, x, y, 0, screen.mouseReleased(x, y, 0));
                }
                return;
            }
            MC.player.closeContainer();
            next();
        } else if (stage < GallerySet.MACHINES.length + SHOTS.length) {
            Shot shot = SHOTS[stage - GallerySet.MACHINES.length];
            if (age == 1) {
                MC.options.fov().set(shot.fov);
                task = server.submit(() -> {
                    server.getPlayerList().getPlayer(id).teleportTo(server.overworld(), shot.x, shot.feet, shot.z, shot.yaw, shot.pitch);
                });
            } else if (age > 70 && MC.screen == null) {
                check(Math.abs(MC.player.getY() - shot.feet) < 0.1, "camera height");
                Path dir = Files.createDirectories(Path.of(output));
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    check(image.getWidth() >= 960 && image.getHeight() >= 540, "window resolution");
                    image.writeToFile(dir.resolve(shot.name + ".png"));
                }
                next();
            }
        } else {
            if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                if (!reloadStarted) {
                    reloadStarted = true;
                    JeiReview.reload(server);
                    return;
                }
                if (!JeiReview.reloaded()) return;
            }
            CoffeeWork.LOGGER.info("Gallery verification complete");
            next();
            MC.stop();
        }
    }
}
