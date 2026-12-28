package com.ashfalls.client;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Greys leaves that have the same colour in every biome. Items keep their colour. */
public record GreyLeaves(BlockTintSource vanilla) implements BlockTintSource {
    @Override
    public int color(BlockState state) {
        return vanilla.color(state);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return AshenFoliage.tint(pos, vanilla.colorInWorld(state, level, pos));
    }
}
