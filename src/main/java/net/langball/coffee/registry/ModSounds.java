package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTER =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, CoffeeWork.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> KUSA_NOSHI_TO_NE = register("records.kusa_noshi_to_ne");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAZY_LADY_KAGUYA = register("records.lazy_lady_kaguya");
    public static final DeferredHolder<SoundEvent, SoundEvent> THE_GRIMOIRE_OF_MARISA = register("records.the_grimoire_of_marisa");

    private ModSounds() {
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String id) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, id);
        return REGISTER.register(id, () -> SoundEvent.createVariableRangeEvent(location));
    }
}
