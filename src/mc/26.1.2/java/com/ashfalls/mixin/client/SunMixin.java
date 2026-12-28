package com.ashfalls.mixin.client;

import com.ashfalls.client.StormView;
import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Turns the sun into a dim red disc behind the haze. */
@Mixin(SkyRenderer.class)
abstract class SunMixin {
    @ModifyArg(method = "renderSun", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform"))
    private Vector4fc ashfalls$redSun(Vector4fc color) {
        if (StormView.isClear()) {
            return color;
        }
        float[] sun = StormView.sun(StormView.framePartial());
        return new Vector4f(sun[0], sun[1], sun[2], color.w() * sun[3]);
    }
}
