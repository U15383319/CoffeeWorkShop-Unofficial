package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.effect.CaffeineEffect;
import net.langball.coffee.effect.GoldenHeartEffect;
import net.langball.coffee.effect.RelaxEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> REGISTER =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, CoffeeWork.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> RELAX = REGISTER.register("relax",
            RelaxEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> CAFFEINE = REGISTER.register("caffeine", CaffeineEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> GOLDEN_HEART = REGISTER.register("golden_heart", GoldenHeartEffect::new);

    private ModEffects() {
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }
}
