package net.langball.coffee;

import com.mojang.logging.LogUtils;
import net.langball.coffee.registry.ModBlocks;
import net.langball.coffee.registry.ModBlockEntities;
import net.langball.coffee.registry.ModCreativeTabs;
import net.langball.coffee.registry.ModEffects;
import net.langball.coffee.registry.ModItems;
import net.langball.coffee.registry.ModMenus;
import net.langball.coffee.registry.ModRecipes;
import net.langball.coffee.registry.ModSounds;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

@Mod(CoffeeWork.MODID)
public final class CoffeeWork {
    public static final String MODID = "coffeework";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CoffeeWork(IEventBus modBus, ModContainer container) {
        modBus.addListener((RegisterCapabilitiesEvent event) ->
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MACHINE.get(),
                        (machine, side) -> machine.items()));

        ModBlocks.register(modBus);
        ModSounds.register(modBus);
        ModItems.register(modBus);
        ModEffects.register(modBus);
        ModBlockEntities.register(modBus);
        ModMenus.register(modBus);
        ModRecipes.register(modBus);
        ModCreativeTabs.register(modBus);

        container.registerConfig(ModConfig.Type.COMMON, CoffeeConfig.SPEC);
        NeoForge.EVENT_BUS.register(CommonEvents.class);

        LOGGER.info("Loading Coffee Workshop for NeoForge 1.21.1 ({} blocks, {} items)",
                ModBlocks.ENTRIES.size(), ModItems.ENTRIES.size());
    }
}
