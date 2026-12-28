package com.ashfalls.client;

import net.minecraft.client.renderer.fog.FogData;

/** Turns the game's fog into ash fog. */
public final class AshFog {
    private AshFog() {
    }

    public static void apply(FogData fog, float partial) {
        if (StormView.isClear()) {
            return;
        }
        float[] color = StormView.tint(fog.color.x, fog.color.y, fog.color.z, StormView.haze(partial), partial);
        fog.color.set(color[0], color[1], color[2], fog.color.w);

        float end = Math.min(fog.environmentalEnd, fog.renderDistanceEnd);
        float limit = StormView.fogEnd(end, partial);
        if (limit < end) {
            fog.environmentalStart = Math.min(fog.environmentalStart, limit * 0.1F);
            fog.environmentalEnd = limit;
            fog.skyEnd = Math.min(fog.skyEnd, limit);
            fog.cloudEnd = Math.min(fog.cloudEnd, limit);
        }
    }
}
