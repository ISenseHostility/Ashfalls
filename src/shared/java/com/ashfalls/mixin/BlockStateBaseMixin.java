package com.ashfalls.mixin;

import com.ashfalls.ash.AshCrops;
import com.ashfalls.ash.AshFall;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hooks every block state, rather than CropBlock, so that crops from other mods are covered as well. */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {
    @Shadow
    protected abstract BlockState asState();

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void ashfalls$smother(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        BlockState state = asState();
        if (state.is(BlockTags.CROPS) ? AshCrops.isSmothered(level, pos, state) : AshFall.isGrassUnderAsh(level, pos, state)) {
            info.cancel();
        }
    }

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void ashfalls$enrich(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        BlockState state = asState();
        if (state.is(BlockTags.CROPS)) {
            AshCrops.afterGrowthTick(level, pos, state, random);
        }
    }

    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void ashfalls$growOnAshenFarmland(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (AshCrops.standsOnAshenFarmland(asState(), level, pos)) {
            info.setReturnValue(true);
        }
    }
}
