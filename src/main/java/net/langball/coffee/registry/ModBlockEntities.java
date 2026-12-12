package net.langball.coffee.registry;

import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.entity.MachineBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, CoffeeWork.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> MACHINE = REGISTER.register("machine", () ->
            BlockEntityType.Builder.of(MachineBlockEntity::new, machineBlocks()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }

    private static Block[] machineBlocks() {
        return ModBlocks.ENTRIES.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith("grinder")
                        || entry.getKey().startsWith("coffeemachine")
                        || entry.getKey().startsWith("icecreammachine")
                        || entry.getKey().startsWith("roller")
                        || entry.getKey().startsWith("oven")
                        || entry.getKey().equals("soda_machine_bottom"))
                .map(entry -> entry.getValue().get())
                .toArray(Block[]::new);
    }
}
