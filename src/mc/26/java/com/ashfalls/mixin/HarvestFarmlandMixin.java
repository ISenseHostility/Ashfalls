package com.ashfalls.mixin;

import com.ashfalls.ash.AshCrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Farmers clear Withered Crops, and then plant on the empty spot like they always do. */
@Mixin(HarvestFarmland.class)
abstract class HarvestFarmlandMixin {
    @Shadow
    private BlockPos aboveFarmlandPos;

    @Inject(method = "validPos", at = @At("RETURN"), cancellable = true)
    private void ashfalls$goToWithered(BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue() && AshCrops.canFarmerClear(level, pos)) {
            info.setReturnValue(true);
        }
    }

    /** Runs once the farmer has arrived, just before the game looks at what grows there. */
    @Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V",
            at = @At(value = "INVOKE", ordinal = 0,
                    target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private void ashfalls$clearWithered(ServerLevel level, Villager farmer, long time, CallbackInfo info) {
        if (AshCrops.canFarmerClear(level, aboveFarmlandPos)) {
            level.destroyBlock(aboveFarmlandPos, true, farmer);
        }
    }
}
