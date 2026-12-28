package com.ashfalls.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;

/** Client calls that changed between Minecraft versions. This copy is for 1.20.1 and 1.21.1. */
final class ClientMc {
    private ClientMc() {
    }

    /** Share of particles to show under the player's Particles video setting. */
    static double particleShare() {
        return switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> 1;
            case DECREASED -> 0.5;
            case MINIMAL -> 0.15;
        };
    }

    static void addFlake(ClientLevel level, double x, double y, double z, double windX, double windZ) {
        Minecraft.getInstance().particleEngine.add(new AshFlake(level, x, y, z, windX, windZ));
    }

    /** Has the game redraw 16 by 16 by 16 blocks of terrain when it gets to it. */
    static void rebuildSection(ClientLevel level, int x, int y, int z) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(x, y, z);
    }

    static Holder<Biome> holder(ClientLevel level, Biome biome) {
        return level.registryAccess().registryOrThrow(Registries.BIOME).wrapAsHolder(biome);
    }
}
