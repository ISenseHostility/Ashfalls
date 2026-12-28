package com.ashfalls.mixin.client;

import com.ashfalls.client.GlowRenderer;
import com.ashfalls.client.StormView;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Turns the sun into a dim red disc behind the haze, and lets lights glow in the fog. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Shadow
    private ClientLevel level;

    /** The first texture bound while drawing the sky is the sun, the second is the moon. */
    @Inject(method = "renderSky", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"))
    private void ashfalls$redSun(CallbackInfo info) {
        if (!StormView.isClear()) {
            float partial = StormView.framePartial();
            float[] sun = StormView.sun(partial);
            RenderSystem.setShaderColor(sun[0], sun[1], sun[2], sun[3] * (1 - level.getRainLevel(partial)));
        }
    }

    @Inject(method = "renderSky", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"))
    private void ashfalls$paleMoon(CallbackInfo info) {
        if (!StormView.isClear()) {
            float partial = StormView.framePartial();
            RenderSystem.setShaderColor(1, 1, 1, StormView.sun(partial)[3] * (1 - level.getRainLevel(partial)));
        }
    }

    /** The game calls this in any weather. By now everything that can hide a halo has been drawn. */
    @Inject(method = "renderSnowAndRain", at = @At("HEAD"))
    private void ashfalls$glow(LightTexture light, float partial, double cameraX, double cameraY, double cameraZ, CallbackInfo info) {
        GlowRenderer.draw(light, cameraX, cameraY, cameraZ, partial);
    }
}
