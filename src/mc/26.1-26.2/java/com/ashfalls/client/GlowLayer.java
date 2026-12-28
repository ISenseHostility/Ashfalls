package com.ashfalls.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;

/** How halos are drawn. This copy is for 26.1 and 26.2. */
public final class GlowLayer {
    /** Halos must not hide what is behind them, so these leave no depth behind. */
    private static final SingleQuadParticle.Layer PLAIN = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, RenderPipelines.WEATHER_NO_DEPTH_WRITE);
    /** Improved transparency sorts by depth instead. */
    private static final SingleQuadParticle.Layer SORTED = new SingleQuadParticle.Layer(
            true, TextureAtlas.LOCATION_PARTICLES, RenderPipelines.WEATHER_DEPTH_WRITE);

    private GlowLayer() {
    }

    public static SingleQuadParticle.Layer get() {
        return Minecraft.getInstance().options.improvedTransparency().get() ? SORTED : PLAIN;
    }
}
