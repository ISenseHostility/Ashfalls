package com.ashfalls.block;

import com.ashfalls.AshContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Ash on the ground, 1 to 7 layers deep. The eighth layer turns it into an {@link AshBlock}. */
public class AshLayerBlock extends SnowLayerBlock {
    public static final int MAX_LAYERS = 8;

    public AshLayerBlock(Properties properties) {
        super(properties);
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
        return state != null && state.getValue(LAYERS) >= MAX_LAYERS ? AshContent.ashBlock.defaultBlockState() : state;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.below()).is(AshContent.ASH_CANNOT_SETTLE_ON) && super.canSurvive(state, level, pos);
    }
}
