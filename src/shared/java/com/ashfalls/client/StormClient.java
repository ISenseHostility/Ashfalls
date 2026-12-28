package com.ashfalls.client;

import com.ashfalls.AshConfig;
import com.ashfalls.platform.Mc;
import com.ashfalls.storm.StormPhase;
import com.ashfalls.storm.StormSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Drives the storm on the client: falling ash, wind and distant rumbles. */
public final class StormClient {
    private static final double RADIUS = 18;
    private static final double BELOW = 6;
    private static final double ABOVE = 10;

    private static ClientLevel lastLevel;
    private static WindSound wind;
    private static StormPhase lastPhase = StormPhase.CALM;
    private static int nextRumble;

    private StormClient() {
    }

    /** Called at the end of every client tick. */
    public static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) {
            if (lastLevel != null) {
                lastLevel = null;
                wind = null;
                lastPhase = StormPhase.CALM;
                StormView.reset();
                AshenFoliage.leave();
                LanternGlow.leave();
            }
            return;
        }
        lastLevel = level;
        if (minecraft.isPaused()) {
            return;
        }
        BlockPos eyes = BlockPos.containing(player.getEyePosition());
        StormView.tick(level.getBrightness(LightLayer.SKY, eyes));
        StormSync storm = StormView.storm();
        AshenFoliage.tick(level, player, storm, minecraft.options.getEffectiveRenderDistance());
        LanternGlow.tick(level, player);
        if (storm.phase() == StormPhase.ACTIVE && storm.inAsh()) {
            dropAsh(level, player, storm);
        }
        playSounds(minecraft, player, storm);
        lastPhase = storm.phase();
    }

    private static void dropAsh(ClientLevel level, LocalPlayer player, StormSync storm) {
        RandomSource random = level.getRandom();
        double density = storm.tier().particles * AshConfig.PARTICLES.get() * ClientMc.particleShare();
        int count = (int) density + (random.nextDouble() < density - (int) density ? 1 : 0);
        double windX = Mth.cos(storm.wind()) * storm.tier().wind;
        double windZ = Mth.sin(storm.wind()) * storm.tier().wind;
        // Flakes further out than this are lost in the fog.
        double radius = Math.min(RADIUS, storm.tier().viewDistance * 0.7);
        for (int i = 0; i < count; i++) {
            // Start upwind, so flakes blow past the player rather than away.
            double x = player.getX() + (random.nextDouble() * 2 - 1) * radius - windX * 20;
            double y = player.getEyeY() - BELOW + random.nextDouble() * (BELOW + ABOVE);
            double z = player.getZ() + (random.nextDouble() * 2 - 1) * radius - windZ * 20;
            if (y > level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z))) {
                ClientMc.addFlake(level, x, y, z, windX, windZ);
            }
        }
    }

    private static void playSounds(Minecraft minecraft, LocalPlayer player, StormSync storm) {
        boolean blowing = storm.phase() == StormPhase.ACTIVE && storm.inAsh();
        if (blowing && AshConfig.VOLUME.get() > 0 && (wind == null || wind.isStopped())) {
            wind = new WindSound();
            minecraft.getSoundManager().play(wind);
        }
        if (storm.phase() != StormPhase.WARNING || !storm.inAsh()) {
            return;
        }
        if (lastPhase != StormPhase.WARNING) {
            nextRumble = 0;
        }
        if (nextRumble-- <= 0) {
            RandomSource random = player.getRandom();
            nextRumble = 160 + random.nextInt(160);
            float volume = AshConfig.VOLUME.get().floatValue() * (0.5F + 0.5F * StormView.outdoors());
            if (volume > 0) {
                minecraft.getSoundManager().play(new SimpleSoundInstance(Mc.id("weather.rumble"), SoundSource.WEATHER, volume,
                        0.5F + random.nextFloat() * 0.15F, SoundInstance.createUnseededRandom(), false, 0,
                        SoundInstance.Attenuation.NONE, 0, 0, 0, true));
            }
        }
    }

    /** How loud the wind should be right now, before the volume setting. */
    static float windStrength() {
        StormSync storm = StormView.storm();
        if (storm.phase() != StormPhase.ACTIVE || !storm.inAsh()) {
            return 0;
        }
        return switch (storm.tier()) {
            case LIGHT -> 0.15F;
            case ASHFALL -> 0.35F;
            case ASHSTORM -> 0.8F;
        };
    }
}
