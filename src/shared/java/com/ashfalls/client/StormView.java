package com.ashfalls.client;

import com.ashfalls.AshConfig;
import com.ashfalls.storm.StormPhase;
import com.ashfalls.storm.StormSync;
import com.ashfalls.storm.StormTier;

/**
 * How the storm looks right now on this client. Values glide towards their targets every tick
 * and are blended between ticks, so nothing jumps when a phase changes or a player walks indoors.
 */
public final class StormView {
    /** Dull rust grey of the sky and fog, before it is scaled by daylight. */
    private static final float[] LIGHT_ASH = {0.60F, 0.54F, 0.48F};
    private static final float[] HEAVY_ASH = {0.44F, 0.36F, 0.31F};
    /** Fog distance that counts as no fog at all. */
    private static final float CLEAR_VIEW = 1024;

    private static StormSync storm = StormSync.CALM;
    private static float framePartial;
    private static boolean inAir = true;
    private static final Glide HAZE = new Glide(0.02F);
    private static final Glide THICKNESS = new Glide(0.02F);
    private static final Glide DARKNESS = new Glide(0.02F);
    private static final Glide OUTDOORS = new Glide(0.08F);

    private StormView() {
    }

    /** Called when the server sends the state of the storm. */
    public static void accept(StormSync sync) {
        storm = sync;
    }

    public static void reset() {
        storm = StormSync.CALM;
        HAZE.jump(0);
        THICKNESS.jump(0);
        DARKNESS.jump(0);
        OUTDOORS.jump(1);
    }

    /** @param skyLight sky light at the player's eyes, 0 to 15 */
    static void tick(int skyLight) {
        storm = storm.next();
        float haze = 0;
        float view = CLEAR_VIEW;
        float left = storm.length() == 0 ? 0 : (float) storm.ticksLeft() / storm.length();
        switch (storm.phase()) {
            case WARNING -> {
                haze = 0.9F * (1 - left);
                view = mix(CLEAR_VIEW, 160, 1 - left);
            }
            case ACTIVE -> {
                haze = 1;
                view = storm.tier().viewDistance;
            }
            case AFTERMATH -> {
                haze = 0.65F * Math.min(1, left * 1.5F);
                view = mix(CLEAR_VIEW, 200, Math.min(1, left * 1.5F));
            }
            default -> {
            }
        }
        if (!storm.inAsh()) {
            haze *= 0.5F;
            view = CLEAR_VIEW;
        }
        HAZE.tick(haze);
        // Gliding on 1/distance makes the fog close in evenly to the eye.
        THICKNESS.tick(1 / view - 1 / CLEAR_VIEW);
        DARKNESS.tick(storm.tier() == StormTier.LIGHT ? 0 : storm.tier() == StormTier.ASHFALL ? 0.5F : 1);
        OUTDOORS.tick(Math.max(0, Math.min(1, (skyLight - 2) / 9F)));
    }

    /** Remembers how far this frame is between two ticks and whether the camera is in air, for hooks that are not told. */
    public static void beginFrame(float partial, boolean cameraInAir) {
        framePartial = partial;
        inAir = cameraInAir;
    }

    static boolean inAir() {
        return inAir;
    }

    public static float framePartial() {
        return framePartial;
    }

    static StormSync storm() {
        return storm;
    }

    /** 0 deep indoors or underground, 1 under open sky. */
    static float outdoors() {
        return OUTDOORS.now;
    }

    /** Strength of the tint on sky and fog, 0 to 1. */
    public static float haze(float partial) {
        return HAZE.at(partial);
    }

    public static boolean isClear() {
        return HAZE.now < 0.001F && HAZE.before < 0.001F;
    }

    /** Distance at which ash hides everything, or a value past {@code normal} when it does not. */
    public static float fogEnd(float normal, float partial) {
        float thickness = THICKNESS.at(partial) * OUTDOORS.at(partial) * AshConfig.FOG.get().floatValue();
        return Math.min(normal, 1 / (thickness + 1 / CLEAR_VIEW));
    }

    /** Blends a colour towards ash, keeping its brightness so nights stay dark. */
    public static float[] tint(float red, float green, float blue, float amount, float partial) {
        float light = Math.max(red, Math.max(green, blue));
        float heavy = DARKNESS.at(partial);
        return new float[]{
                mix(red, mix(LIGHT_ASH[0], HEAVY_ASH[0], heavy) * light, amount),
                mix(green, mix(LIGHT_ASH[1], HEAVY_ASH[1], heavy) * light, amount),
                mix(blue, mix(LIGHT_ASH[2], HEAVY_ASH[2], heavy) * light, amount)
        };
    }

    /** Colour of the sun behind the haze: red, green, blue and brightness. */
    public static float[] sun(float partial) {
        float haze = haze(partial);
        float dim = mix(1, mix(0.75F, 0.25F, DARKNESS.at(partial)), haze);
        return new float[]{1, mix(1, 0.32F, haze), mix(1, 0.16F, haze), dim};
    }

    private static float mix(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    /** A value that eases towards its target. */
    private static final class Glide {
        private final float speed;
        private float before;
        private float now;

        Glide(float speed) {
            this.speed = speed;
        }

        void tick(float target) {
            before = now;
            now += (target - now) * speed;
        }

        void jump(float value) {
            before = value;
            now = value;
        }

        float at(float partial) {
            return mix(before, now, partial);
        }
    }
}
