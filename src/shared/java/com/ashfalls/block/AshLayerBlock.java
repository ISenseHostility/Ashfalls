package com.ashfalls.block;

import com.ashfalls.AshContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Ash on the ground, 1 to 7 layers deep. The eighth layer turns it into an {@link AshBlock}. */
public class AshLayerBlock extends SnowLayerBlock {
    public static final int MAX_LAYERS = 8;
    /** False when a player placed it. Storms and rain leave that alone. Ash from before 1.3.1 counts as natural. */
    public static final BooleanProperty NATURAL = AshBlock.NATURAL;

    public AshLayerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(NATURAL, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(NATURAL);
    }

    /** The block for a depth of ash left by a storm. */
    public static BlockState withLayers(int layers) {
        return layers >= MAX_LAYERS
                ? AshContent.ashBlock.defaultBlockState().setValue(AshBlock.NATURAL, true)
                : AshContent.ashLayer.defaultBlockState().setValue(LAYERS, layers);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        return state.getValue(LAYERS) >= MAX_LAYERS ? AshContent.ashBlock.defaultBlockState() : state.setValue(NATURAL, false);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.below()).is(AshContent.ASH_CANNOT_SETTLE_ON) && super.canSurvive(state, level, pos);
    }
}
