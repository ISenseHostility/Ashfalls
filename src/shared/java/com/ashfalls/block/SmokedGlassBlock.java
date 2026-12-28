package com.ashfalls.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Glass that lets light through, but dimmer. */
public class SmokedGlassBlock extends HalfTransparentBlock {
    /** Light levels lost on the way through. Daylight still arrives bright enough for crops. */
    private static final int DIMMING = 4;

    public SmokedGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    /** Name up to 1.21.1. It cannot be marked as an override because later versions do not have it. */
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return DIMMING;
    }

    /** Name from 26.1 on. */
    public int getLightDampening(BlockState state) {
        return DIMMING;
    }
}
