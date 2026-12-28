package com.ashfalls.block;

import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormLevel;
import com.ashfalls.storm.StormPhase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A weather vane that points at an approaching storm. It gives a redstone signal during the warning, and a
 * comparator reads the same strength from the warning until the last ash has fallen.
 */
public class AshVaneBlock extends Block {
    /** Strength of the storm: 0 for none, then 1 to 3 for the tiers. */
    public static final IntegerProperty STORM = IntegerProperty.create("storm", 0, 3);
    /** Whether the storm is still on its way. */
    public static final BooleanProperty WARNING = BooleanProperty.create("warning");
    private static final int SIGNAL_PER_TIER = 5;
    private static final int CHECK_TICKS = 20;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

    public AshVaneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(STORM, 0).setValue(WARNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, STORM, WARNING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING,
                rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    // --- watching the sky

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved) {
        if (!before.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState now = look(state, level, pos);
        if (now != state) {
            level.setBlock(pos, now, Block.UPDATE_ALL);
        }
        level.scheduleTick(pos, this, CHECK_TICKS);
    }

    /** Wakes up vanes that were placed without a tick, for example by a map editor. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 1);
    }

    private static BlockState look(BlockState state, ServerLevel level, BlockPos pos) {
        Storm storm = StormLevel.get(level);
        boolean warning = storm.phase() == StormPhase.WARNING;
        if ((!warning && !storm.isActive()) || !AshPlaces.allows(level, pos)) {
            return state.setValue(STORM, 0).setValue(WARNING, false);
        }
        return state.setValue(STORM, storm.tier().ordinal() + 1).setValue(WARNING, warning)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, upwind(storm.wind()));
    }

    /** The side the wind comes from. */
    private static Direction upwind(float wind) {
        float x = -Mth.cos(wind);
        float z = -Mth.sin(wind);
        if (Math.abs(x) > Math.abs(z)) {
            return x > 0 ? Direction.EAST : Direction.WEST;
        }
        return z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    // --- redstone. Methods without @Override only exist in some Minecraft versions.

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return ownSignal(state, level, pos);
    }

    public int ownSignal(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(WARNING) ? strength(state) : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return strength(state);
    }

    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return strength(state);
    }

    private static int strength(BlockState state) {
        return state.getValue(STORM) * SIGNAL_PER_TIER;
    }
}
