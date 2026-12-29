package com.ashfalls.mixin.client;

import com.ashfalls.client.AshFog;
import com.ashfalls.client.StormView;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goes before other mods, because Sodium copies the fog at the same point and has to get the one with ash in it. */
@Mixin(value = FogRenderer.class, priority = 900)
abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void ashfalls$closeIn(Camera camera, int renderDistance, DeltaTracker time, float darken, ClientLevel level,
            boolean bossFog, CallbackInfoReturnable<FogData> info) {
        float partial = time.getGameTimeDeltaPartialTick(false);
        boolean inAir = camera.getFogType() == FogType.NONE;
        StormView.beginFrame(partial, inAir);
        if (inAir) {
            AshFog.apply(info.getReturnValue(), partial);
        }
    }
}
