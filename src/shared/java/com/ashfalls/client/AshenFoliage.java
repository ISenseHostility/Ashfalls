package com.ashfalls.client;

import com.ashfalls.AshConfig;
import com.ashfalls.storm.AshBiomes;
import com.ashfalls.storm.StormSync;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Greys the colour of grass and leaves. That colour is baked into the terrain, so it changes in a few small
 * steps, and each step spreads outwards from the player over a while instead of rebuilding everything at once.
 */
public final class AshenFoliage {
    private static final int STEPS = 8;
    /** Ticks one step takes to reach the edge of the view. */
    private static final int SPREAD_TICKS = 600;
    private static final int MAX_CHUNKS_PER_TICK = 4;
    /** A world that was grey before the player arrived should not visibly fade in. */
    private static final int ARRIVAL_TICKS = 100;
    /** Share of red, green and blue in warm ash grey, and how much paler than the plant it is. */
    private static final float[] ASH = {1.04F, 1.0F, 0.94F};
    private static final float PALER = 1.2F;

    // Read by the threads that build terrain.
    private static volatile int step;
    private static volatile AshBiomes biomes = AshBiomes.ALL;
    private static volatile ClientLevel level;
    private static final Map<Biome, Boolean> ALLOWED = new ConcurrentHashMap<>();

    private static int ticksInLevel;
    /** Next chunk of the running spread, counted in rings around its centre, or -1 when there is none. */
    private static int next = -1;
    private static int centerX;
    private static int centerZ;
    private static int radius;

    private AshenFoliage() {
    }

    static void leave() {
        level = null;
        step = 0;
        next = -1;
        biomes = AshBiomes.ALL;
        ALLOWED.clear();
    }

    static void tick(ClientLevel current, LocalPlayer player, StormSync storm, int viewDistance) {
        if (current != level) {
            leave();
            level = current;
            ticksInLevel = 0;
            // What is known about the storm still belongs to the dimension the player came from.
            return;
        }
        ticksInLevel++;
        if (next < 0) {
            int wanted = AshConfig.GREY_FOLIAGE.get() ? Math.round(storm.grey() * STEPS) : 0;
            if (wanted == step && (step == 0 || storm.biomes().equals(biomes))) {
                return;
            }
            biomes = storm.biomes();
            ALLOWED.clear();
            step = wanted;
            current.clearTintCaches();
            BlockPos center = player.blockPosition();
            centerX = SectionPos.blockToSectionCoord(center.getX());
            centerZ = SectionPos.blockToSectionCoord(center.getZ());
            radius = viewDistance + 1;
            next = 0;
        }
        spread(current);
    }

    private static void spread(ClientLevel current) {
        int width = radius * 2 + 1;
        int total = width * width;
        int count = ticksInLevel < ARRIVAL_TICKS ? total : Math.min(MAX_CHUNKS_PER_TICK, total / SPREAD_TICKS + 1);
        for (int i = 0; i < count && next < total; i++, next++) {
            rebuild(current, next);
        }
        if (next >= total) {
            next = -1;
        }
    }

    /** Rebuilds the parts of a chunk with plants in them. Chunks are numbered in square rings from the centre out. */
    private static void rebuild(ClientLevel current, int number) {
        int ring = (int) Math.ceil((Math.sqrt(number + 1) - 1) / 2);
        int x = 0;
        int z = 0;
        if (ring > 0) {
            int place = number - (2 * ring - 1) * (2 * ring - 1);
            int along = place % (2 * ring) - ring;
            switch (place / (2 * ring)) {
                case 0 -> {
                    x = along;
                    z = -ring;
                }
                case 1 -> {
                    x = ring;
                    z = along;
                }
                case 2 -> {
                    x = -along;
                    z = ring;
                }
                default -> {
                    x = -ring;
                    z = -along;
                }
            }
        }
        LevelChunk chunk = current.getChunkSource().getChunk(centerX + x, centerZ + z, false);
        if (chunk == null) {
            return;
        }
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            if (!sections[i].hasOnlyAir() && sections[i].maybeHas(AshenFoliage::isTinted)) {
                ClientMc.rebuildSection(current, centerX + x, current.getSectionYFromSectionIndex(i), centerZ + z);
            }
        }
    }

    private static boolean isTinted(BlockState state) {
        Block block = state.getBlock();
        return block instanceof LeavesBlock || block instanceof GrassBlock || block instanceof TallGrassBlock
                || block instanceof DoublePlantBlock || block instanceof VineBlock || block instanceof SugarCaneBlock;
    }

    /** Greys a plant colour, given the biome it grows in. */
    public static int tint(Biome biome, int color) {
        return step == 0 || !allows(biome) ? color : grey(color);
    }

    /** Greys a plant colour that does not depend on the biome, such as that of spruce leaves. */
    public static int tint(BlockPos pos, int color) {
        ClientLevel world = level;
        return step == 0 || world == null || !biomes.isEverywhere() && !allows(world.getBiome(pos).value()) ? color : grey(color);
    }

    private static boolean allows(Biome biome) {
        AshBiomes where = biomes;
        ClientLevel world = level;
        return where.isEverywhere() || world == null
                || ALLOWED.computeIfAbsent(biome, key -> where.allows(ClientMc.holder(world, key)));
    }

    private static int grey(int color) {
        float amount = (float) step / STEPS;
        int red = color >> 16 & 255;
        int green = color >> 8 & 255;
        int blue = color & 255;
        float light = (red * 0.3F + green * 0.59F + blue * 0.11F) * PALER;
        return color & 0xFF000000 | mix(red, light * ASH[0], amount) << 16
                | mix(green, light * ASH[1], amount) << 8 | mix(blue, light * ASH[2], amount);
    }

    private static int mix(int from, float to, float amount) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * amount)));
    }
}
