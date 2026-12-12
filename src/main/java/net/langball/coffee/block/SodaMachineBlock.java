package net.langball.coffee.block;

import net.langball.coffee.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class SodaMachineBlock extends MachineBlock {
    public SodaMachineBlock() {
        super(Kind.SODA_MACHINE, false);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1
                || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockState topState = ModBlocks.get("soda_machine_top").get().defaultBlockState()
                    .setValue(SodaMachineTopBlock.FACING, state.getValue(FACING));
            level.setBlock(pos.above(), topState, 3);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        super.onRemove(state, level, pos, newState, moving);
        if (!state.is(newState.getBlock())) {
            BlockPos above = pos.above();
            if (level.getBlockState(above).is(ModBlocks.get("soda_machine_top").get())) {
                level.removeBlock(above, false);
            }
        }
    }
}
