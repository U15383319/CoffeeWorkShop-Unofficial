package net.langball.coffee;

import net.langball.coffee.registry.ModEffects;
import net.langball.coffee.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.bus.api.SubscribeEvent;

public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onPlayerSleep(CanPlayerSleepEvent event) {
        Player player = event.getEntity();
        if (player.hasEffect(ModEffects.CAFFEINE)) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
            player.displayClientMessage(Component.translatable("coffeework.message.bed.caffeine"), true);
        }
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER) {
            return;
        }

        event.getTrades().get(1).add((trader, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD), new ItemStack(ModItems.get("coffee_seeds").get(), 2),
                16, 2, 0.05F));
        event.getTrades().get(2).add((trader, random) -> new MerchantOffer(
                new ItemCost(ModItems.get("coffee_bean").get(), 8), new ItemStack(Items.EMERALD),
                16, 10, 0.05F));
        event.getTrades().get(3).add((trader, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 4), new ItemStack(ModItems.get("coffee_latte").get()),
                12, 20, 0.05F));
    }
}
