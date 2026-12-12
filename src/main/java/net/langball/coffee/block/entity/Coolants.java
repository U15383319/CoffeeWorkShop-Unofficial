package net.langball.coffee.block.entity;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.langball.coffee.CoffeeWork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;

/** Forge 47 equivalent of the synced coolant item data map. */
public final class Coolants {
    private static final ResourceLocation FILE = new ResourceLocation(CoffeeWork.MODID, "data_maps/item/coolant_ticks.json");
    private static volatile Map<Item, Integer> values = Map.of();

    private Coolants() {}

    public static Map<Item, Integer> current() {
        return values;
    }

    private static void reload(ResourceManager manager) {
        var result = new HashMap<Item, Integer>();
        for (var resource : manager.getResourceStack(FILE)) {
            try (var reader = resource.openAsReader()) {
                var data = GsonHelper.parse(reader);
                if (GsonHelper.getAsBoolean(data, "replace", false)) result.clear();
                if (data.has("remove")) {
                    for (var id : data.getAsJsonArray("remove")) {
                        BuiltInRegistries.ITEM.getOptional(new ResourceLocation(id.getAsString())).ifPresent(result::remove);
                    }
                }
                for (var entry : GsonHelper.getAsJsonObject(data, "values").entrySet()) {
                    int ticks = entry.getValue().getAsInt();
                    if (ticks < 1 || ticks > Short.MAX_VALUE) throw new IllegalArgumentException(entry.getKey());
                    BuiltInRegistries.ITEM.getOptional(new ResourceLocation(entry.getKey()))
                            .ifPresent(item -> result.put(item, ticks));
                }
            } catch (IOException | RuntimeException ex) {
                CoffeeWork.LOGGER.error("Invalid coolant data in {}", resource.sourcePackId(), ex);
            }
        }
        values = Map.copyOf(result);
    }

    private record Sync(Map<Item, Integer> entries) {}

    public static void register() {
        var channel = NetworkRegistry.newSimpleChannel(new ResourceLocation(CoffeeWork.MODID, "coolant_ticks"),
                () -> "1", "1"::equals, "1"::equals);
        channel.messageBuilder(Sync.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeMap(msg.entries, (b, item) -> b.writeId(BuiltInRegistries.ITEM, item),
                        (b, ticks) -> b.writeVarInt(ticks)))
                .decoder(buf -> new Sync(buf.readMap(b -> b.readById(BuiltInRegistries.ITEM), b -> b.readVarInt())))
                .consumerMainThread((msg, ctx) -> values = Map.copyOf(msg.entries)).add();
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener((ResourceManagerReloadListener) Coolants::reload));
        MinecraftForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> {
            var target = event.getPlayer() == null ? PacketDistributor.ALL.noArg() : PacketDistributor.PLAYER.with(event::getPlayer);
            channel.send(target, new Sync(values));
        });
    }
}
