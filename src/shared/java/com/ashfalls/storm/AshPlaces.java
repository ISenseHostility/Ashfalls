package com.ashfalls.storm;

import com.ashfalls.AshConfig;
import com.ashfalls.platform.Mc;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/** Decides where ash can fall. */
public final class AshPlaces {
    private AshPlaces() {
    }

    public static boolean allows(ServerLevel level) {
        return AshConfig.DIMENSIONS.get().contains(Mc.dimensionId(level));
    }

    public static boolean allows(ServerLevel level, BlockPos pos) {
        AshBiomes biomes = AshBiomes.fromConfig();
        return biomes.isEverywhere() || biomes.allows(level.getBiome(pos));
    }

    /** Whether nothing solid is above this spot. Glass and leaves count as a roof. */
    public static boolean isOpen(ServerLevel level, BlockPos pos) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() <= pos.getY();
    }
}
