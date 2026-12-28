package com.ashfalls.mixin;

import com.ashfalls.AshContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Counts Ashen Farmland as farmland when crops work out their growth speed. Later versions use a block tag. */
@Mixin(CropBlock.class)
abstract class CropBlockMixin {
    @Redirect(method = "getGrowthSpeed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/BlockGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState ashfalls$treatAsFarmland(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(AshContent.ashenFarmland)
                ? Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, state.getValue(FarmBlock.MOISTURE))
                : state;
    }
}
