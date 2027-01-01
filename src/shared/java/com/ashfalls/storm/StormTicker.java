package com.ashfalls.storm;

import com.ashfalls.AshConfig;
import com.ashfalls.Ashfalls;
import com.ashfalls.ash.AshExposure;
import com.ashfalls.platform.Mc;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Runs the storm of one dimension once per tick and keeps its players informed. */
public final class StormTicker {
    private static final int RESYNC_TICKS = 100;

    private final ServerLevel level;
    private final Map<ServerPlayer, StormSync> told = new WeakHashMap<>();
    private long lastDayTime = Long.MIN_VALUE;
    private int lastRevision = -1;

    public StormTicker(ServerLevel level) {
        this.level = level;
    }

    /** Whether storms start on their own here. They wait while the weather stands still. */
    public static boolean mayStart(ServerLevel level) {
        return AshConfig.STORMS_ENABLED.get() && Mc.weatherAdvances(level);
    }

    public void tick(Storm storm) {
        boolean allowed = AshPlaces.allows(level);
        if (!allowed && (storm.phase() != StormPhase.CALM || storm.grey() > 0)) {
            storm.forget(level.getRandom());
        }
        if (allowed) {
            storm.tick(level.getRandom(), dayTicks(), mayStart(level));
            if (storm.isActive() && level.isRaining()) {
                Mc.stopRain(level, storm.ticksLeft());
            }
            Mc.saveStorm(level);
        }
        boolean changed = storm.revision() != lastRevision;
        lastRevision = storm.revision();
        told.keySet().removeIf(player -> player.level() != level);
        AshBiomes biomes = AshBiomes.fromConfig();
        for (ServerPlayer player : level.players()) {
            boolean inAsh = storm.phase() != StormPhase.CALM && AshPlaces.allows(level, player.blockPosition());
            sync(player, storm, inAsh, biomes, changed);
            AshExposure.tick(level, storm, player, inAsh);
        }
    }

    /** Sends the storm when something changed, and now and then so the client's timer stays right. */
    private void sync(ServerPlayer player, Storm storm, boolean inAsh, AshBiomes biomes, boolean changed) {
        StormSync last = told.get(player);
        boolean due = (storm.phase() != StormPhase.CALM || storm.grey() > 0) && (level.getGameTime() + player.getId()) % RESYNC_TICKS == 0;
        if (changed || due || last == null || last.inAsh() != inAsh
                || last.grey() > 0 != storm.grey() > 0 || !last.biomes().equals(biomes)) {
            StormSync sync = storm.sync(inAsh, biomes);
            told.put(player, sync);
            Ashfalls.platform().sendStorm(player, sync);
        }
    }

    /** Ticks the in-game clock moved. A night slept through counts in full, other jumps count as one tick. */
    private int dayTicks() {
        long now = Mc.dayTime(level);
        long moved = lastDayTime == Long.MIN_VALUE ? 1 : now - lastDayTime;
        lastDayTime = now;
        return moved >= 1 && moved <= 24000 ? (int) moved : 1;
    }
}
