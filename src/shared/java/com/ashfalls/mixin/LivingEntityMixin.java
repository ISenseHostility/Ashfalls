package com.ashfalls.mixin;

import com.ashfalls.AshConfig;
import com.ashfalls.ash.AshExposure;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mobs multiply how far they can notice someone by this value, so lowering it hides the wearer of a cloak. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void ashfalls$hideInAsh(CallbackInfoReturnable<Double> info) {
        if (AshExposure.isCloaked((LivingEntity) (Object) this)) {
            info.setReturnValue(info.getReturnValue() * (1 - AshConfig.CLOAK.get()));
        }
    }
}
