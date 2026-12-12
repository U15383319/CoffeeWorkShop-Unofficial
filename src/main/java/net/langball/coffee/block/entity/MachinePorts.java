package net.langball.coffee.block.entity;

import com.mojang.serialization.Codec;
import net.langball.coffee.CoffeeWork;
import net.langball.coffee.block.MachineBlock.Kind;
import net.langball.coffee.block.SodaMachineBlock;
import net.langball.coffee.registry.ModBlockEntities;
import net.langball.coffee.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

import static net.langball.coffee.block.entity.MachineBlockEntity.*;

/** External inventory views. Player menus use the real slots, including manual input and removal. */
public record MachinePorts(MachineBlockEntity machine, @Nullable Direction side) implements IItemHandler {
    private static final Codec<Integer> TICKS = Codec.intRange(1, Short.MAX_VALUE);
    public static final DataMapType<Item, Integer> COOLANT_TICKS = DataMapType.builder(
            ResourceLocation.fromNamespaceAndPath(CoffeeWork.MODID, "coolant_ticks"), Registries.ITEM, TICKS)
            .synced(TICKS, false).build();

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MACHINE.get(), MachinePorts::new);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.MACHINE.get(),
                (machine, side) -> machine.waterTank());
        var top = ModBlocks.get("soda_machine_top").get();
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, side) -> {
            var bottom = bottom(level.getBlockEntity(pos.below()));
            return bottom == null ? null : new MachinePorts(bottom, side);
        }, top);
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, be, side) -> {
            var bottom = bottom(level.getBlockEntity(pos.below()));
            return bottom == null ? null : bottom.waterTank();
        }, top);
    }

    @Nullable
    private static MachineBlockEntity bottom(BlockEntity be) {
        return be instanceof MachineBlockEntity machine && machine.getBlockState().getBlock() instanceof SodaMachineBlock
                ? machine : null;
    }

    @Override
    public int getSlots() {
        return machine.items().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return machine.items().getStackInSlot(slot);
    }

    @Override
    public int getSlotLimit(int slot) {
        return machine.items().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (machine.isRemoved() || side == Direction.DOWN || stack.isEmpty()) return false;
        if (slot == SLOT_INPUT) {
            return (side == null || side == Direction.UP || machine.kind() == Kind.COFFEE_MACHINE)
                    && machine.hasRecipe(stack);
        }
        return side != Direction.UP && machine.items().isItemValid(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? machine.items().insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (machine.isRemoved() || (side != null && side != Direction.DOWN)) return ItemStack.EMPTY;
        if (slot != SLOT_OUTPUT && !machine.isRemainder(slot)) return ItemStack.EMPTY;
        return machine.items().extractItem(slot, amount, simulate);
    }
}
