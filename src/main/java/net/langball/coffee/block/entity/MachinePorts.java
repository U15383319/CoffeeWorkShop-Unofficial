package net.langball.coffee.block.entity;

import net.langball.coffee.block.MachineBlock.Kind;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import static net.langball.coffee.block.entity.MachineBlockEntity.*;

/** External inventory views. Player menus use the real slots, including manual input and removal. */
public record MachinePorts(MachineBlockEntity machine, @Nullable Direction side) implements IItemHandler {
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
