package net.langball.coffee.block.entity;

import net.langball.coffee.block.MachineBlock;
import net.langball.coffee.menu.MachineMenu;
import net.langball.coffee.recipe.MachineRecipe;
import net.langball.coffee.registry.ModBlockEntities;
import net.langball.coffee.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.langball.coffee.registry.ModItems;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;
    // Keep legacy slot indices stable. The soda machine uses the fuel position for glasses.
    public static final int SLOT_GLASS = SLOT_FUEL;
    public static final int SLOT_WATER = 3;
    public static final int DATA_COUNT = 5;
    public static final int BUCKET = 1000;
    public static final int PER_CUP = BUCKET / 8;

    private final ItemStackHandler items;
    @Nullable private final FluidTank water;
    private int remainders;

    private ItemStackHandler createInventory(boolean soda) {
        return new ItemStackHandler(soda ? 4 : 3) {
            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return switch (slot) {
                    case SLOT_INPUT -> true;
                    case SLOT_FUEL -> soda ? stack.is(ModItems.get("cup_glass").get())
                            : kind() != MachineBlock.Kind.COFFEE_MACHINE && fuelDuration(kind(), stack) > 0;
                    case SLOT_WATER -> soda && stack.is(Items.WATER_BUCKET);
                    default -> false;
                };
            }

            @Override
            protected void onContentsChanged(int slot) {
                remainders &= ~(1 << slot);
                setChanged();
            }
        };
    }

    private int burnTime;
    private int burnTimeTotal;
    private int progress;
    private int progressTotal = 200;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> burnTimeTotal;
                case 2 -> progress;
                case 3 -> progressTotal;
                case 4 -> water == null ? 0 : water.getFluidAmount();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> burnTimeTotal = value;
                case 2 -> progress = value;
                case 3 -> progressTotal = value;
                default -> { }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE.get(), pos, state);
        boolean soda = kind() == MachineBlock.Kind.SODA_MACHINE;
        items = createInventory(soda);
        water = soda ? new FluidTank(BUCKET, stack -> stack.is(Fluids.WATER)) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        } : null;
    }

    @Nullable
    public IFluidHandler waterTank() {
        return water;
    }

    public boolean hasRecipe(ItemStack stack) {
        return level != null && !stack.isEmpty() && level.getRecipeManager()
                .getRecipeFor(ModRecipes.type(kind()).get(), new SingleRecipeInput(stack), level).isPresent();
    }

    public boolean isRemainder(int slot) {
        return (remainders & (1 << slot)) != 0;
    }

    private boolean prepareSoda() {
        if (water == null) return true;
        // A bucket is indivisible. Leave it pending until the tank can hold all eight cups.
        if (water.isEmpty() && items.getStackInSlot(SLOT_WATER).is(Items.WATER_BUCKET)) {
            water.fill(new FluidStack(Fluids.WATER, BUCKET), IFluidHandler.FluidAction.EXECUTE);
            returnCraftingRemainder(SLOT_WATER, items.extractItem(SLOT_WATER, 1, false));
        }
        return water.getFluidAmount() >= PER_CUP && items.getStackInSlot(SLOT_GLASS).is(ModItems.get("cup_glass").get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity machine) {
        MachineBlock.Kind kind = machine.kind();
        ItemStack input = machine.items.getStackInSlot(SLOT_INPUT);
        SingleRecipeInput recipeInput = new SingleRecipeInput(input.copy());
        Optional<MachineRecipe> recipe = level.getRecipeManager()
                .getRecipeFor(ModRecipes.type(kind).get(), recipeInput, level).map(holder -> holder.value());

        if (machine.burnTime > 0) {
            machine.burnTime--;
        }

        boolean requiresFuel = kind != MachineBlock.Kind.COFFEE_MACHINE && kind != MachineBlock.Kind.SODA_MACHINE;
        boolean canProcess = machine.prepareSoda() && recipe.filter(machine::canAcceptResult).isPresent();
        if (canProcess && requiresFuel && machine.burnTime <= 0) {
            machine.consumeFuel(kind);
        }

        boolean running = canProcess && (!requiresFuel || machine.burnTime > 0);
        if (running) {
            MachineRecipe activeRecipe = recipe.orElseThrow();
            machine.progressTotal = Math.max(1, activeRecipe.processingTime());
            machine.progress++;
            if (machine.progress >= machine.progressTotal) {
                machine.craft(activeRecipe, recipeInput);
                machine.progress = 0;
            }
        } else if (machine.progress > 0) {
            machine.progress = Math.max(0, machine.progress - 2);
        }

        if (state.hasProperty(MachineBlock.LIT) && state.getValue(MachineBlock.LIT) != running) {
            level.setBlock(pos, state.setValue(MachineBlock.LIT, running), 3);
        }
        machine.setChanged();
    }

    private void consumeFuel(MachineBlock.Kind kind) {
        ItemStack fuel = items.getStackInSlot(SLOT_FUEL);
        int duration = fuelDuration(kind, fuel);
        if (duration <= 0) {
            return;
        }
        burnTime = duration;
        burnTimeTotal = duration;
        ItemStack consumed = items.extractItem(SLOT_FUEL, 1, false);
        returnCraftingRemainder(SLOT_FUEL, consumed);
    }

    public static int fuelDuration(MachineBlock.Kind kind, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (kind == MachineBlock.Kind.ICECREAM_MACHINE) {
            Integer ticks = stack.getItemHolder().getData(MachinePorts.COOLANT_TICKS);
            return ticks == null ? 0 : ticks;
        }
        return stack.getBurnTime(RecipeType.SMELTING);
    }

    private boolean canAcceptResult(MachineRecipe recipe) {
        ItemStack result = recipe.getResultItem(level.registryAccess());
        ItemStack output = items.getStackInSlot(SLOT_OUTPUT);
        if (result.isEmpty()) return false;
        if (output.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(output, result)) return false;
        return output.getCount() + result.getCount() <= Math.min(output.getMaxStackSize(), items.getSlotLimit(SLOT_OUTPUT));
    }

    private void craft(MachineRecipe recipe, SingleRecipeInput recipeInput) {
        ItemStack result = recipe.assemble(recipeInput, level.registryAccess());
        ItemStack output = items.getStackInSlot(SLOT_OUTPUT);
        if (water != null) {
            water.drain(PER_CUP, IFluidHandler.FluidAction.EXECUTE);
            items.extractItem(SLOT_GLASS, 1, false);
        }
        ItemStack consumed = items.extractItem(SLOT_INPUT, 1, false);
        returnCraftingRemainder(SLOT_INPUT, consumed);
        if (output.isEmpty()) {
            items.setStackInSlot(SLOT_OUTPUT, result.copy());
        } else {
            output.grow(result.getCount());
        }
    }

    private void returnCraftingRemainder(int preferredSlot, ItemStack consumed) {
        if (!consumed.hasCraftingRemainingItem()) {
            return;
        }
        ItemStack remaining = consumed.getCraftingRemainingItem();
        if (items.getStackInSlot(preferredSlot).isEmpty()) {
            items.setStackInSlot(preferredSlot, remaining);
            remainders |= 1 << preferredSlot;
            return;
        }
        if (!remaining.isEmpty() && level != null) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), remaining);
        }
    }

    public MachineBlock.Kind kind() {
        if (getBlockState().getBlock() instanceof MachineBlock block) {
            return block.kind();
        }
        return MachineBlock.Kind.GRINDER;
    }

    public ItemStackHandler items() {
        return items;
    }

    public ContainerData data() {
        return data;
    }

    public int processingProgress() {
        return progress;
    }

    public int processingTotal() {
        return progressTotal;
    }

    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(),
                    worldPosition.getZ(), items.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new MachineMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Remainders", remainders);
        if (water != null) water.writeToNBT(registries, tag);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnTimeTotal", burnTimeTotal);
        tag.putInt("Progress", progress);
        tag.putInt("ProgressTotal", progressTotal);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        CompoundTag inventory = tag.getCompound("Items").copy();
        inventory.putInt("Size", items.getSlots());
        items.deserializeNBT(registries, inventory);
        remainders = tag.getInt("Remainders");
        if (water != null) water.readFromNBT(registries, tag);
        burnTime = tag.getInt("BurnTime");
        burnTimeTotal = tag.getInt("BurnTimeTotal");
        progress = tag.getInt("Progress");
        progressTotal = Math.max(1, tag.getInt("ProgressTotal"));
    }

}
