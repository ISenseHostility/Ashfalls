package com.ashfalls.mixin.client;

import com.ashfalls.client.GlowLayer;
import com.ashfalls.client.LanternGlow;
import com.ashfalls.platform.Mc;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the glow of lights in the fog along with the particles. */
@Mixin(ParticleEngine.class)
abstract class ParticleEngineMixin {
    @Unique
    private final QuadParticleRenderState ashfalls$halos = new QuadParticleRenderState();

    @Inject(method = "extract", at = @At("TAIL"))
    private void ashfalls$glow(ParticlesRenderState particles, Frustum frustum, Camera camera, float partial, CallbackInfo info) {
        if (!LanternGlow.isVisible()) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES)
                .getSprite(Mc.id(LanternGlow.SPRITE));
        SingleQuadParticle.Layer layer = GlowLayer.get();
        Quaternionf turn = camera.rotation();
        Vec3 from = camera.position();
        ashfalls$halos.clear();
        LanternGlow.draw(from.x, from.y, from.z, partial, (x, y, z, size, stage, red, green, blue, alpha) -> ashfalls$halos.add(
                layer, x, y, z, turn.x, turn.y, turn.z, turn.w, size,
                sprite.getU(LanternGlow.u(stage, false)), sprite.getU(LanternGlow.u(stage, true)),
                sprite.getV(LanternGlow.v(stage, true)), sprite.getV(LanternGlow.v(stage, false)),
                ARGB.colorFromFloat(alpha, red, green, blue), LanternGlow.FULL_BRIGHT));
        particles.add(ashfalls$halos);
    }
}
