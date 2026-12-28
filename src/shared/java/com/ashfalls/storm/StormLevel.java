package com.ashfalls.storm;

import net.minecraft.server.level.ServerLevel;

/** Added to {@link ServerLevel} by a mixin so the storm can be reached without a lookup. */
public interface StormLevel {
    Storm ashfalls$storm();

    static Storm get(ServerLevel level) {
        return ((StormLevel) level).ashfalls$storm();
    }
}
