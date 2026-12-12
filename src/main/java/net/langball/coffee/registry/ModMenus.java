package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.menu.MachineMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTER =
            DeferredRegister.create(BuiltInRegistries.MENU, CoffeeWork.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MACHINE = REGISTER.register("machine",
            () -> IMenuTypeExtension.create(MachineMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }
}
