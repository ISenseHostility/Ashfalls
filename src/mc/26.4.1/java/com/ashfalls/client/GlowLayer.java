package com.ashfalls.client;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.texture.TextureAtlas;

/** How halos are drawn. This copy is for 26.4. */
public final class GlowLayer {
    /** Rain and snow use this too. It does not hide what is behind it. */
    private static final SingleQuadParticle.Layer LAYER = new SingleQuadParticle.Layer(true, TextureAtlas.LOCATION_PARTICLES,
            stage -> RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.WEATHER, stage)));

    private GlowLayer() {
    }

    public static SingleQuadParticle.Layer get() {
        return LAYER;
    }
}
