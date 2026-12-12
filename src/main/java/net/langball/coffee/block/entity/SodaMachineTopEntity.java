package net.langball.coffee.block.entity;

import net.langball.coffee.block.SodaMachineBlock;
import net.langball.coffee.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

/** Forge exposes item capabilities through block entities. Only the base owns an inventory. */
public final class SodaMachineTopEntity extends BlockEntity {
    public SodaMachineTopEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SODA_TOP.get(), pos, state);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !isRemoved() && level != null
                && level.getBlockEntity(worldPosition.below()) instanceof MachineBlockEntity base
                && base.getBlockState().getBlock() instanceof SodaMachineBlock) {
            return base.getCapability(cap, side);
        }
        return super.getCapability(cap, side);
    }
}
