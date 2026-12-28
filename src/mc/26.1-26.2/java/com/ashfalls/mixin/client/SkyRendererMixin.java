package com.ashfalls.mixin.client;

import com.ashfalls.client.StormView;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.util.ARGB;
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
        float[] color = StormView.tint(ARGB.redFloat(sky.skyColor), ARGB.greenFloat(sky.skyColor), ARGB.blueFloat(sky.skyColor), haze, partial);
        sky.skyColor = ARGB.colorFromFloat(ARGB.alphaFloat(sky.skyColor), color[0], color[1], color[2]);
        sky.starBrightness *= 1 - haze;
    }
}
