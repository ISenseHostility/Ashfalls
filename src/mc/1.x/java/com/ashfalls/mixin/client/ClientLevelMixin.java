package com.ashfalls.mixin.client;

import com.ashfalls.client.StormView;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tints the sky and clouds and hides the stars behind the haze. */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void ashfalls$tintSky(Vec3 pos, float partial, CallbackInfoReturnable<Vec3> info) {
        ashfalls$tint(partial, info);
    }

    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void ashfalls$tintClouds(float partial, CallbackInfoReturnable<Vec3> info) {
        ashfalls$tint(partial, info);
    }

    @Inject(method = "getStarBrightness", at = @At("RETURN"), cancellable = true)
    private void ashfalls$hideStars(float partial, CallbackInfoReturnable<Float> info) {
        if (!StormView.isClear()) {
            info.setReturnValue(info.getReturnValue() * (1 - StormView.haze(partial)));
        }
    }

    @Unique
    private static void ashfalls$tint(float partial, CallbackInfoReturnable<Vec3> info) {
        if (StormView.isClear()) {
            return;
        }
        Vec3 color = info.getReturnValue();
        float[] tinted = StormView.tint((float) color.x, (float) color.y, (float) color.z, StormView.haze(partial), partial);
        info.setReturnValue(new Vec3(tinted[0], tinted[1], tinted[2]));
    }
}
