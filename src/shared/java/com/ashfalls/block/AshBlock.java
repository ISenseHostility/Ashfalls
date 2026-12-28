package com.ashfalls.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A full block of ash. Falls like sand. */
public class AshBlock extends FallingBlock {
    /** True when a storm left it. Only natural ash is washed away by rain, so builds are safe. */
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");
    private static final int DUST_COLOR = 0xFF6E6A66;

    public AshBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(NATURAL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NATURAL);
    }

    /** Needed from 1.20.3 to 26.2. Other versions do not have this method, so it cannot be marked as an override. */
    public MapCodec<AshBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return DUST_COLOR;
    }
}
