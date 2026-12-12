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
    private static final String[] MACHINES = {
        "grinder_off", "coffeemachine_off", "icecreammachine_off", "roller_off", "oven_off"
    };

    private static BlockPos machinePos(int index) {
        return new BlockPos(6 + index, 121, 10);
    }

    private static int ticks, stage = -2, since;
    private static boolean sawProgress;
    private static int outputTicks;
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
                || stage > MACHINES.length) return;
        ticks++;
        check(ticks - since < 2400, "timeout at step " + stage + " on " + MC.screen);
        if (stage == -2) {
            if (!(MC.screen instanceof TitleScreen) || MC.getOverlay() != null) return;
            next();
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
                for (int i = 0; i < MACHINES.length; i++) {
                    level.setBlockAndUpdate(machinePos(i), ModBlocks.get(MACHINES[i]).get().defaultBlockState());
                }
            });
            next();
            return;
        }
        int age = ticks - since;
        if (stage < MACHINES.length) {
            int index = stage;
            var pos = machinePos(index);
            if (age < 15 || !(MC.level.getBlockEntity(pos) instanceof MachineBlockEntity)) return;
            if (MC.screen == null) {
                if (age % 40 != 15) return;
                task = server.submit(() -> {
                    var machine = (MachineBlockEntity) server.overworld().getBlockEntity(pos);
                    if (index == 1) machine.items().setStackInSlot(0, new ItemStack(ModItems.get("coffee_powder").get()));
                    var level = server.overworld();
                    var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
                    level.getBlockState(pos).use(level, server.getPlayerList().getPlayer(id), InteractionHand.MAIN_HAND, hit);
                });
                return;
            }
            check(MC.screen instanceof MachineScreen, "wrong machine screen " + MC.screen);
            var menu = ((MachineScreen) MC.screen).getMenu();
            check(menu.kind() == MachineBlock.Kind.fromBlockId(MACHINES[index]), "machine kind");
            check(menu.slots.size() == (index == 1 ? 38 : 39), "slot count");
            check(!menu.getSlot(menu.layout().machineSlotCount()-1).mayPlace(new ItemStack(ModItems.get("cup").get())), "output slot");
            if (age < 30) return;
            if (index == 1) {
                if (!sawProgress && menu.progressPixels(100) >= 40) {
                    capture("coffee_machine_running");
                    sawProgress = true;
                }
                if (!menu.getSlot(1).getItem().is(ModItems.get("espresso").get())) return;
                // The network updates slots before the next frame is drawn.
                if (++outputTicks < 8) return;
                check(sawProgress, "coffee progress was never synced");
                check(menu.getSlot(0).getItem().isEmpty(), "coffee powder not consumed");
            }
            capture(menu.kind().serializedName());
            CoffeeWork.LOGGER.info("Client test verified {} screen, {} slots", menu.kind(), menu.slots.size());
            MC.player.closeContainer();
            next();
        } else {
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
