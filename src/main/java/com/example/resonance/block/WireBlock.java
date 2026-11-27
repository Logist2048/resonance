package com.example.resonance.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.RandomSource;

import java.util.EnumMap;
import java.util.Map;

public class WireBlock extends Block {
    public static final Map<Direction, BooleanProperty> CONNECTIONS = new EnumMap<>(Direction.class);

    private static final VoxelShape CORE = Shapes.box(0.375D, 0.375D, 0.375D, 0.625D, 0.625D, 0.625D);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);

    static {
        CONNECTIONS.put(Direction.NORTH, BlockStateProperties.NORTH);
        CONNECTIONS.put(Direction.SOUTH, BlockStateProperties.SOUTH);
        CONNECTIONS.put(Direction.WEST, BlockStateProperties.WEST);
        CONNECTIONS.put(Direction.EAST, BlockStateProperties.EAST);
        CONNECTIONS.put(Direction.UP, BlockStateProperties.UP);
        CONNECTIONS.put(Direction.DOWN, BlockStateProperties.DOWN);

        ARMS.put(Direction.NORTH, Shapes.box(0.375D, 0.375D, 0.0D, 0.625D, 0.625D, 0.375D));
        ARMS.put(Direction.SOUTH, Shapes.box(0.375D, 0.375D, 0.625D, 0.625D, 0.625D, 1.0D));
        ARMS.put(Direction.WEST, Shapes.box(0.0D, 0.375D, 0.375D, 0.375D, 0.625D, 0.625D));
        ARMS.put(Direction.EAST, Shapes.box(0.625D, 0.375D, 0.375D, 1.0D, 0.625D, 0.625D));
        ARMS.put(Direction.UP, Shapes.box(0.375D, 0.625D, 0.375D, 0.625D, 1.0D, 0.625D));
        ARMS.put(Direction.DOWN, Shapes.box(0.375D, 0.0D, 0.375D, 0.625D, 0.375D, 0.625D));
    }

    public WireBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (BooleanProperty property : CONNECTIONS.values()) {
            state = state.setValue(property, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTIONS.values().toArray(BooleanProperty[]::new));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return refresh(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        BooleanProperty property = CONNECTIONS.get(direction);
        if (property == null) {
            return state;
        }
        return state.setValue(property, canConnect(neighborState));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            applyRefreshed(level, pos, state);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (!level.isClientSide()) {
            applyRefreshed(level, pos, state);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Map.Entry<Direction, BooleanProperty> entry : CONNECTIONS.entrySet()) {
            if (state.getValue(entry.getValue())) {
                shape = Shapes.or(shape, ARMS.get(entry.getKey()));
            }
        }
        return shape;
    }

    public static boolean isNode(BlockState state) {
        Block block = state.getBlock();
        return block instanceof WireBlock || block instanceof PylonBlock || block instanceof SpeakerBlock;
    }

    private static boolean canConnect(BlockState neighborState) {
        return isNode(neighborState);
    }

    private static BlockState refresh(BlockGetter level, BlockPos pos, BlockState state) {
        for (Map.Entry<Direction, BooleanProperty> entry : CONNECTIONS.entrySet()) {
            Direction direction = entry.getKey();
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            state = state.setValue(entry.getValue(), canConnect(neighbor));
        }
        return state;
    }

    private void applyRefreshed(Level level, BlockPos pos, BlockState state) {
        BlockState refreshed = refresh(level, pos, state);
        if (refreshed != state) {
            level.setBlock(pos, refreshed, Block.UPDATE_ALL);
        }
    }
}
