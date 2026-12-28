package com.ashfalls.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What is left of a crop after an Ashstorm. Drops its seed and nothing else. */
public class WitheredCropsBlock extends VegetationBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    public WitheredCropsBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WitheredSeed.PROPERTY, WitheredSeed.WHEAT));
    }

    /** Needed up to 26.2. It does not exist from 26.3 on, so it cannot be marked as an override. */
    public MapCodec<? extends VegetationBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WitheredSeed.PROPERTY);
    }

    @Override
    protected boolean mayPlaceOn(BlockState soil, BlockGetter level, BlockPos pos) {
        return soil.getBlock() instanceof FarmlandBlock;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
