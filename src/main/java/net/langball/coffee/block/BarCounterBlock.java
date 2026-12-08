package net.langball.coffee.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class BarCounterBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    private static final VoxelShape COUNTERTOP = Block.box(0.0D, 14.0D, 0.0D, 16.0D, 16.0D, 16.0D);

    private static final Map<Direction, VoxelShape> STRAIGHT_SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> OUTER_LEFT_SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> OUTER_RIGHT_SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> INNER_LEFT_SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> INNER_RIGHT_SHAPES = new EnumMap<>(Direction.class);

    static {
        // Base boxes for unrotated facing=NORTH (customer overhang at north z=0..4)
        // Straight cabinet: x=0..16, z=4..16
        STRAIGHT_SHAPES.put(Direction.NORTH, Shapes.or(COUNTERTOP, Block.box(0, 0, 4, 16, 14, 16)));
        STRAIGHT_SHAPES.put(Direction.EAST, Shapes.or(COUNTERTOP, Block.box(0, 0, 0, 12, 14, 16)));
        STRAIGHT_SHAPES.put(Direction.SOUTH, Shapes.or(COUNTERTOP, Block.box(0, 0, 0, 16, 14, 12)));
        STRAIGHT_SHAPES.put(Direction.WEST, Shapes.or(COUNTERTOP, Block.box(4, 0, 0, 16, 14, 16)));

        // Convex corner cabinets (one quadrant): SE, SW, NW, NE
        VoxelShape quadSE = Shapes.or(COUNTERTOP, Block.box(4, 0, 4, 16, 14, 16));
        VoxelShape quadSW = Shapes.or(COUNTERTOP, Block.box(0, 0, 4, 12, 14, 16));
        VoxelShape quadNW = Shapes.or(COUNTERTOP, Block.box(0, 0, 0, 12, 14, 12));
        VoxelShape quadNE = Shapes.or(COUNTERTOP, Block.box(4, 0, 0, 16, 14, 12));

        OUTER_LEFT_SHAPES.put(Direction.NORTH, quadSE);
        OUTER_LEFT_SHAPES.put(Direction.EAST, quadSW);
        OUTER_LEFT_SHAPES.put(Direction.SOUTH, quadNW);
        OUTER_LEFT_SHAPES.put(Direction.WEST, quadNE);

        OUTER_RIGHT_SHAPES.put(Direction.NORTH, quadSW);
        OUTER_RIGHT_SHAPES.put(Direction.EAST, quadNW);
        OUTER_RIGHT_SHAPES.put(Direction.SOUTH, quadNE);
        OUTER_RIGHT_SHAPES.put(Direction.WEST, quadSE);

        // Concave corner cabinets (3 quadrants filled, 4x4 notch in one corner)
        VoxelShape notchNW = Shapes.or(COUNTERTOP, Block.box(0, 0, 4, 16, 14, 16), Block.box(4, 0, 0, 16, 14, 4));
        VoxelShape notchNE = Shapes.or(COUNTERTOP, Block.box(0, 0, 4, 16, 14, 16), Block.box(0, 0, 0, 12, 14, 4));
        VoxelShape notchSE = Shapes.or(COUNTERTOP, Block.box(0, 0, 0, 16, 14, 12), Block.box(0, 0, 12, 12, 14, 16));
        VoxelShape notchSW = Shapes.or(COUNTERTOP, Block.box(0, 0, 0, 16, 14, 12), Block.box(4, 0, 12, 16, 14, 16));

        INNER_LEFT_SHAPES.put(Direction.NORTH, notchNW);
        INNER_LEFT_SHAPES.put(Direction.EAST, notchNE);
        INNER_LEFT_SHAPES.put(Direction.SOUTH, notchSE);
        INNER_LEFT_SHAPES.put(Direction.WEST, notchSW);

        INNER_RIGHT_SHAPES.put(Direction.NORTH, notchNE);
        INNER_RIGHT_SHAPES.put(Direction.EAST, notchSE);
        INNER_RIGHT_SHAPES.put(Direction.SOUTH, notchSW);
        INNER_RIGHT_SHAPES.put(Direction.WEST, notchNW);
    }

    public BarCounterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, Shape.STRAIGHT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState state = defaultBlockState().setValue(FACING, facing);
        return state.setValue(SHAPE, resolveShape(state, context.getLevel(), context.getClickedPos()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(SHAPE, resolveShape(state, level, pos));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case STRAIGHT -> STRAIGHT_SHAPES.get(facing);
            case OUTER_LEFT -> OUTER_LEFT_SHAPES.get(facing);
            case OUTER_RIGHT -> OUTER_RIGHT_SHAPES.get(facing);
            case INNER_LEFT -> INNER_LEFT_SHAPES.get(facing);
            case INNER_RIGHT -> INNER_RIGHT_SHAPES.get(facing);
        };
    }

    private static Shape resolveShape(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);

        BlockState behind = level.getBlockState(pos.relative(facing.getOpposite()));
        if (behind.getBlock() instanceof BarCounterBlock) {
            Direction behindFacing = behind.getValue(FACING);
            if (behindFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, behindFacing)) {
                return behindFacing == facing.getCounterClockWise() ? Shape.OUTER_LEFT : Shape.OUTER_RIGHT;
            }
        }

        BlockState front = level.getBlockState(pos.relative(facing));
        if (front.getBlock() instanceof BarCounterBlock) {
            Direction frontFacing = front.getValue(FACING);
            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, frontFacing.getOpposite())) {
                return frontFacing == facing.getCounterClockWise() ? Shape.INNER_LEFT : Shape.INNER_RIGHT;
            }
        }

        return Shape.STRAIGHT;
    }

    private static boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        BlockState neighbor = level.getBlockState(pos.relative(side));
        return !(neighbor.getBlock() instanceof BarCounterBlock)
                || neighbor.getValue(FACING) != state.getValue(FACING);
    }

    public enum Shape implements StringRepresentable {
        STRAIGHT("straight"),
        OUTER_LEFT("outer_left"),
        OUTER_RIGHT("outer_right"),
        INNER_LEFT("inner_left"),
        INNER_RIGHT("inner_right");

        private final String name;

        Shape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
