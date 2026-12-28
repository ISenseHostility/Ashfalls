package com.ashfalls.mixin;

import com.ashfalls.AshConfig;
import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.StormLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An Ashstorm blots out the sun, so undead stay safe under it. */
@Mixin(Mob.class)
abstract class MobMixin {
    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void ashfalls$hideSun(CallbackInfoReturnable<Boolean> info) {
        Mob mob = (Mob) (Object) this;
        if (mob.level() instanceof ServerLevel level && AshConfig.UNDEAD.get()
                && StormLevel.get(level).isAshstorm() && AshPlaces.allows(level, mob.blockPosition())) {
            info.setReturnValue(false);
        }
    }
}
