package com.ashfalls.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Farmland enriched by a storm. Behaves like farmland until its harvests are used up. */
public class AshenFarmlandBlock extends FarmlandBlock {
    public static final int MAX_HARVESTS = 3;
    public static final IntegerProperty HARVESTS = IntegerProperty.create("harvests", 1, MAX_HARVESTS);

    public AshenFarmlandBlock(Properties properties) {
        super(Blocks.DIRT, properties);
        registerDefaultState(defaultBlockState().setValue(HARVESTS, MAX_HARVESTS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HARVESTS);
    }
}
