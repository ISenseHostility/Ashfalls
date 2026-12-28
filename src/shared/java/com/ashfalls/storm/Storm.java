package com.ashfalls.storm;

import com.ashfalls.AshConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.RandomSource;

/** The storm timer of one dimension. Holds no game objects, so it can be saved as plain numbers. */
public final class Storm {
    private static final int TICKS_PER_DAY = 24000;
    /** Plants are at their greyest after this share of the storm, when the ash is at its deepest too. */
    private static final float FULLY_GREY_AT = 0.7F;
    /** Saved numbers are whole, so greyness is stored in millionths. */
    private static final float SAVED_GREY = 1_000_000;

    private StormPhase phase = StormPhase.CALM;
    private StormTier tier = StormTier.LIGHT;
    /** Ticks left in the current phase. While calm this is the time until the next storm, or -1 before it is rolled. */
    private int ticksLeft = -1;
    private int length;
    private float wind;
    /** How grey grass and leaves are, 0 to 1. */
    private float grey;
    /** How grey they were when the last storm ended, which sets the pace of recovery. */
    private float greyest;
    /** Goes up on every phase change so players can be told straight away. */
    private int revision;

    public StormPhase phase() {
        return phase;
    }

    public StormTier tier() {
        return tier;
    }

    public int ticksLeft() {
        return ticksLeft;
    }

    /** Direction the wind blows towards, in radians. */
    public float wind() {
        return wind;
    }

    public float grey() {
        return grey;
    }

    public int revision() {
        return revision;
    }

    public boolean isActive() {
        return phase == StormPhase.ACTIVE;
    }

    public boolean isAshstorm() {
        return isActive() && tier == StormTier.ASHSTORM;
    }

    public StormSync sync(boolean inAsh, AshBiomes biomes) {
        return phase == StormPhase.CALM ? StormSync.calm(grey, biomes)
                : new StormSync(phase, tier, ticksLeft, length, wind, inAsh, grey, biomes);
    }

    /**
     * Moves the timer on by one tick.
     *
     * @param dayTicks how far the in-game day moved, so sleeping through nights brings the next storm closer
     * @param mayStart whether a new storm may begin
     */
    void tick(RandomSource random, int dayTicks, boolean mayStart) {
        tickPlants(dayTicks);
        if (phase == StormPhase.CALM) {
            if (ticksLeft < 0) {
                rollGap(random);
            }
            if (mayStart) {
                ticksLeft = Math.max(0, ticksLeft - dayTicks);
                if (ticksLeft == 0) {
                    warn(rollTier(random), random);
                }
            }
            return;
        }
        if (--ticksLeft > 0) {
            return;
        }
        switch (phase) {
            case WARNING -> enter(StormPhase.ACTIVE, minutes(AshConfig.minutes(tier)));
            case ACTIVE -> enter(StormPhase.AFTERMATH, minutes(AshConfig.AFTERMATH_MINUTES.get()));
            default -> clear(random);
        }
    }

    /** Plants turn grey while ash falls and recover at an even pace afterwards. */
    private void tickPlants(int dayTicks) {
        double recovery = AshConfig.FOLIAGE_RECOVERY_DAYS.get() * TICKS_PER_DAY;
        if (recovery <= 0) {
            grey = 0;
        } else if (!isActive()) {
            grey = Math.max(0, grey - (float) (greyest * dayTicks / recovery));
        } else if (grey < tier.greying) {
            grey = Math.min(tier.greying, grey + tier.greying / (length * FULLY_GREY_AT));
            greyest = grey;
        } else {
            greyest = grey;
        }
    }

    /** Starts the warning, with the storm to follow. */
    public void warn(StormTier next, RandomSource random) {
        tier = next;
        wind = random.nextFloat() * (float) (Math.PI * 2);
        enter(StormPhase.WARNING, AshConfig.WARNING_SECONDS.get() * 20);
    }

    /** Starts ash falling at once, without the warning. */
    public void start(StormTier next, RandomSource random) {
        tier = next;
        wind = random.nextFloat() * (float) (Math.PI * 2);
        enter(StormPhase.ACTIVE, minutes(AshConfig.minutes(next)));
    }

    /** Removes every trace, for dimensions that no longer have storms. */
    void forget(RandomSource random) {
        grey = 0;
        clear(random);
    }

    /** Ends any storm and schedules the next one. */
    public void clear(RandomSource random) {
        phase = StormPhase.CALM;
        rollGap(random);
        revision++;
    }

    private void enter(StormPhase next, int ticks) {
        phase = next;
        length = Math.max(1, ticks);
        ticksLeft = length;
        revision++;
    }

    private void rollGap(RandomSource random) {
        double low = Math.min(AshConfig.MIN_DAYS.get(), AshConfig.MAX_DAYS.get());
        double high = Math.max(AshConfig.MIN_DAYS.get(), AshConfig.MAX_DAYS.get());
        ticksLeft = Math.max(1, (int) ((low + random.nextDouble() * (high - low)) * TICKS_PER_DAY));
        length = ticksLeft;
    }

    private static StormTier rollTier(RandomSource random) {
        int total = 0;
        for (StormTier tier : StormTier.ALL) {
            total += AshConfig.weight(tier);
        }
        if (total <= 0) {
            return StormTier.LIGHT;
        }
        int roll = random.nextInt(total);
        for (StormTier tier : StormTier.ALL) {
            roll -= AshConfig.weight(tier);
            if (roll < 0) {
                return tier;
            }
        }
        return StormTier.LIGHT;
    }

    private static int minutes(double minutes) {
        return (int) Math.round(minutes * 60 * 20);
    }

    public Map<String, Long> save() {
        Map<String, Long> out = new LinkedHashMap<>();
        out.put("phase", (long) phase.ordinal());
        out.put("tier", (long) tier.ordinal());
        out.put("ticks_left", (long) ticksLeft);
        out.put("length", (long) length);
        out.put("wind", (long) Float.floatToIntBits(wind));
        out.put("grey", (long) (grey * SAVED_GREY));
        out.put("greyest", (long) (greyest * SAVED_GREY));
        return out;
    }

    public static Storm load(Map<String, Long> saved) {
        Storm storm = new Storm();
        storm.phase = StormPhase.byIndex(saved.getOrDefault("phase", 0L));
        storm.tier = StormTier.byIndex(saved.getOrDefault("tier", 0L));
        storm.ticksLeft = saved.getOrDefault("ticks_left", -1L).intValue();
        storm.length = saved.getOrDefault("length", 0L).intValue();
        storm.wind = Float.intBitsToFloat(saved.getOrDefault("wind", 0L).intValue());
        // Worlds from version 1.0 do not have these yet.
        storm.grey = saved.getOrDefault("grey", 0L) / SAVED_GREY;
        storm.greyest = saved.getOrDefault("greyest", 0L) / SAVED_GREY;
        return storm;
    }
}
