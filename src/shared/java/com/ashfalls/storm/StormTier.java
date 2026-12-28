package com.ashfalls.storm;

/** The three strengths of ash storm. */
public enum StormTier {
    LIGHT("light", 96, 20, 0.04F, 0.35F),
    ASHFALL("ashfall", 48, 50, 0.10F, 0.65F),
    ASHSTORM("ashstorm", 16, 90, 0.32F, 0.9F);

    public static final StormTier[] ALL = values();

    /** Name used in commands and translations. */
    public final String id;
    /** How far players can see, in blocks. */
    public final float viewDistance;
    /** Ash particles spawned per tick around the player at normal density. */
    public final int particles;
    /** Wind speed in blocks per tick. */
    public final float wind;
    /** How grey grass and leaves get, from 0 to 1. */
    public final float greying;

    StormTier(String id, float viewDistance, int particles, float wind, float greying) {
        this.id = id;
        this.viewDistance = viewDistance;
        this.particles = particles;
        this.wind = wind;
        this.greying = greying;
    }

    public static StormTier byIndex(long index) {
        return ALL[(int) Math.max(0, Math.min(ALL.length - 1, index))];
    }
}
