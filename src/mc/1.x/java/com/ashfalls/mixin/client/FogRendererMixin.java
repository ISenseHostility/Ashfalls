package com.ashfalls.mixin.client;

import com.ashfalls.client.StormView;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void ashfalls$tint(Camera camera, float partial, ClientLevel level, int renderDistance, float darken, CallbackInfo info) {
        StormView.beginFrame(partial, camera.getFluidInCamera() == FogType.NONE);
        if (StormView.isClear() || camera.getFluidInCamera() != FogType.NONE) {
            return;
        }
        float[] color = StormView.tint(fogRed, fogGreen, fogBlue, StormView.haze(partial), partial);
        fogRed = color[0];
        fogGreen = color[1];
        fogBlue = color[2];
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void ashfalls$closeIn(Camera camera, FogRenderer.FogMode mode, float farPlane, boolean thick, float partial, CallbackInfo info) {
        if (StormView.isClear() || camera.getFluidInCamera() != FogType.NONE) {
            return;
        }
        float end = RenderSystem.getShaderFogEnd();
        float limit = StormView.fogEnd(end, partial);
        if (limit < end) {
            RenderSystem.setShaderFogStart(mode == FogRenderer.FogMode.FOG_SKY ? 0 : Math.min(RenderSystem.getShaderFogStart(), limit * 0.1F));
            RenderSystem.setShaderFogEnd(limit);
            RenderSystem.setShaderFogShape(FogShape.SPHERE);
        }
    }
}
