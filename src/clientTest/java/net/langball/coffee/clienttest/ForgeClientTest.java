package net.langball.coffee.clienttest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.langball.coffee.client.screen.MachineScreen;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CoffeeWork.MODID, value = Dist.CLIENT)
public final class ForgeClientTest {
    private record Shot(String name, double x, double feet, double z, float yaw, float pitch, int fov) {}
    private static final Shot[] SHOTS = {
        new Shot("01-coffee-bar", 8.5, 123.25, -1.5, 0, 12, 46),
        new Shot("02-cakes-and-coffee", 5.1, 122.4, 4.7, -45, 21, 37),
        new Shot("03-coffee-garden", 26.8, 122.0, 2.7, 24, 16, 52)
    };
    private static int ticks, stage = -2, since;
    private static boolean capturedSoda, capturedDrop, reloadStarted;
    private static int emptyStage = -1, finishedAt, outputTicks;
    private static MachineScreen reviewScreen;
    private static CompletableFuture<Void> task = CompletableFuture.completedFuture(null);
    private static final Minecraft MC = Minecraft.getInstance();

    private static void next() {
        stage++;
        since = ticks;
        CoffeeWork.LOGGER.info("Client test step {}", stage);
    }

    private static void check(boolean valid, String reason) {
        if (!valid) throw new IllegalStateException("Client test failed: " + reason);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) throws IOException {
        if (event.phase != TickEvent.Phase.END || !Boolean.getBoolean("coffeework.clientTest")
                || stage > GallerySet.MACHINES.length + SHOTS.length) return;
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
            var settings = new LevelSettings("Coffee Workshop Client Test", GameType.CREATIVE, false,
                    Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
            MC.createWorldOpenFlows().createFreshLevel("client-test-" + UUID.randomUUID(), settings,
                    new WorldOptions(120121L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions());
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
            ModBlocks.ENTRIES.forEach((name, block) -> {
                for (var state : block.get().getStateDefinition().getPossibleStates()) {
                    check(MC.getBlockRenderer().getBlockModel(state) != missing, "Missing model " + state);
                }
            });
            CoffeeWork.LOGGER.info("Client test verified item and block models");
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
            if (reviewScreen != null) {
                if (!JeiReview.review(reviewScreen, pos, Path.of("screenshots"), reviewScreen.getMenu().kind().serializedName())) return;
                reviewScreen = null;
                MC.player.closeContainer();
                next();
                return;
            }
            if (MC.screen == null) {
                if (age % 40 != 15) return;
                task = server.submit(() -> {
                    var machine = (MachineBlockEntity) server.overworld().getBlockEntity(pos);
                    if (index == 1) machine.items().setStackInSlot(0, new ItemStack(ModItems.get("coffee_powder").get()));
                    var level = server.overworld();
                    var target = index == 5 ? pos.above() : pos;
                    var hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.NORTH, target, false);
                    level.getBlockState(target).use(level, server.getPlayerList().getPlayer(id), InteractionHand.MAIN_HAND, hit);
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
                check(menu.burnPixels(14) == 0, "expected idle machine");
                Path emptyDir = Files.createDirectories(Path.of("screenshots"));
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
                        var player = server.getPlayerList().getPlayer(id);
                        var inputs = java.util.List.of(new ItemStack(ModItems.get("soda").get(), 8),
                                new ItemStack(ModItems.get("cup_glass").get(), 8),
                                new ItemStack(net.minecraft.world.item.Items.ICE, 4));
                        var container = player.containerMenu;
                        for (int i = 0; i < inputs.size(); i++) {
                            player.getInventory().setItem(i, inputs.get(i).copy());
                            container.quickMoveStack(player, container.slots.size() - 9 + i);
                            check(container.getSlot(i).getItem().is(inputs.get(i).getItem())
                                    && player.getInventory().getItem(i).isEmpty(), "shift input " + i);
                        }
                    }
                });
                return;
            }
            if (index == 1 && !capturedDrop && menu.processingTicks() % 20 >= 5 && menu.processingTicks() % 20 <= 8) {
                Path frames = Files.createDirectories(Path.of("screenshots"));
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    image.writeToFile(frames.resolve("coffee_machine_filling.png"));
                }
                capturedDrop = true;
            }
            if ((index == 1 && outputTicks == 0) || index == 2 || (index == 5 && !capturedSoda)) {
                if (menu.progressPixels(100) < 45) return;
                check(menu.processingTicks() > 0, "active machine animation");
                if (index == 1 && (!capturedDrop || menu.processingTicks() % 20 < 17)) return;
                if (index == 5 && menu.processingTicks() % 14 < 10) return;
            }
            if (index == 1) {
                if (outputTicks == 0) {
                    capture("coffee_machine_running");
                    outputTicks++;
                }
                if (!menu.getSlot(1).getItem().is(ModItems.get("espresso").get())) return;
                if (++outputTicks < 8) return;
                check(menu.getSlot(0).getItem().isEmpty(), "coffee powder not consumed");
            }
            if (index == 5) {
                if (capturedSoda && (!menu.getSlot(3).hasItem() || menu.processingTicks() > 0)) return;
                check(menu.burnPixels(14) > 0 && menu.burnPixels(14) < 14, "coolant sync");
                if (capturedSoda) {
                    check(menu.getSlot(3).getItem().is(ModItems.get("soda_drink").get()), "missing soda output");
                    // A client tick can receive inventory updates before the next frame is rendered.
                    if (finishedAt == 0) finishedAt = ticks;
                    if (ticks - finishedAt < 8) return;
                }
                check(menu.getSlot(2).getItem().getCount() == 3, "coolant consumption");
            }
            Path dir = Files.createDirectories(Path.of("screenshots"));
            try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                String suffix = index == 5 && capturedSoda ? "_finished.png" : ".png";
                image.writeToFile(dir.resolve(menu.kind().serializedName() + suffix));
            }
            if (index == 5 && !capturedSoda) {
                capturedSoda = true;
                return;
            }
            CoffeeWork.LOGGER.info("Client test verified {} screen, {} slots", menu.kind(), menu.slots.size());
            reviewScreen = (MachineScreen) MC.screen;
        } else if (stage < GallerySet.MACHINES.length + SHOTS.length) {
            Shot shot = SHOTS[stage - GallerySet.MACHINES.length];
            if (age == 1) {
                MC.options.fov().set(shot.fov);
                task = server.submit(() -> {
                    server.getPlayerList().getPlayer(id).teleportTo(server.overworld(), shot.x, shot.feet, shot.z, shot.yaw, shot.pitch);
                });
            } else if (age > 70 && MC.screen == null) {
                check(Math.abs(MC.player.getY() - shot.feet) < 0.1, "camera height");
                Path dir = Files.createDirectories(Path.of("screenshots"));
                try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
                    check(image.getWidth() >= 960 && image.getHeight() >= 540, "window resolution");
                    image.writeToFile(dir.resolve(shot.name + ".png"));
                }
                next();
            }
        } else {
            if (!reloadStarted) {
                reloadStarted = true;
                JeiReview.reload(server);
                return;
            }
            if (!JeiReview.reloaded()) return;
            CoffeeWork.LOGGER.info("Forge client test passed");
            next();
            MC.stop();
        }
    }

    private static void capture(String name) throws IOException {
        var dir = Files.createDirectories(Path.of("screenshots"));
        try (var image = Screenshot.takeScreenshot(MC.getMainRenderTarget())) {
            image.writeToFile(dir.resolve(name + ".png"));
        }
    }
}
