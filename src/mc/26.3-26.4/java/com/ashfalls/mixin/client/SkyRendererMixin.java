package com.ashfalls.mixin.client;

import com.ashfalls.client.StormView;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tints the sky and hides the stars behind the haze. */
@Mixin(SkyRenderer.class)
abstract class SkyRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void ashfalls$tintSky(ClientLevel level, float partial, Camera camera, SkyRenderState sky, CallbackInfo info) {
        if (StormView.isClear()) {
            return;
        }
        float haze = StormView.haze(partial);
        // The End leaves this empty.
        if (sky.skyColor != null) {
            float[] color = StormView.tint(sky.skyColor.x(), sky.skyColor.y(), sky.skyColor.z(), haze, partial);
            sky.skyColor = new Vector3f(color[0], color[1], color[2]);
        }
        sky.starBrightness *= 1 - haze;
    }
}
