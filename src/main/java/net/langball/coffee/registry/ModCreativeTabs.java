package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.compat.teastory.TeaStoryCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CoffeeWork.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = REGISTER.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.coffeework"))
            .icon(() -> ModItems.get("cup").get().getDefaultInstance())
            .displayItems((parameters, output) -> ModItems.ENTRIES.forEach((id, item) -> {
                if (TeaStoryCompat.shouldShowInCreative(id)) {
                    output.accept(item.get());
                }
            }))
            .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }
}
