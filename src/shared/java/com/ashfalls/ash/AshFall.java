package com.ashfalls.ash;

import com.ashfalls.AshConfig;
import com.ashfalls.AshContent;
import com.ashfalls.block.AshBlock;
import com.ashfalls.block.AshLayerBlock;
import com.ashfalls.platform.BlockMc;
import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/** Drops ash on loaded chunks while a storm is active, and lets rain wash it away afterwards. */
public final class AshFall {
    private static final int COLUMNS = 256;
    /** Ash reaches its full depth after about this share of the storm. */
    private static final double FULL_DEPTH_AT = 0.7;
    /** Average ticks for rain to take one layer off a spot. */
    private static final double RAIN_TICKS_PER_LAYER = 1200;
    /** Trees shed most of the ash that lands on them. */
    private static final int MAX_LAYERS_ON_LEAVES = 2;

    private AshFall() {
    }

    /** Called for every ticking chunk, once per tick. */
    public static void tickChunk(ServerLevel level, LevelChunk chunk, Storm storm) {
        if (storm.isActive()) {
            each(level, chunk, landingRate(storm.tier()), top -> land(level, storm, top));
        } else if (level.isRaining() && AshConfig.RAIN_CLEARS.get()) {
            each(level, chunk, COLUMNS / RAIN_TICKS_PER_LAYER, top -> wash(level, top));
        }
    }

    /** Average number of columns per chunk that ash lands on each tick. */
    private static double landingRate(StormTier tier) {
        double ticks = AshConfig.minutes(tier) * 60 * 20 * FULL_DEPTH_AT;
        return COLUMNS * Math.max(1, AshConfig.maxLayers(tier)) / ticks * AshConfig.BUILD_UP_SPEED.get();
    }

    private static void each(ServerLevel level, LevelChunk chunk, double rate, java.util.function.Consumer<BlockPos> action) {
        RandomSource random = level.getRandom();
        int count = (int) rate + (random.nextDouble() < rate - (int) rate ? 1 : 0);
        for (int i = 0; i < Math.min(count, COLUMNS); i++) {
            BlockPos column = new BlockPos(chunk.getPos().getMinBlockX() + random.nextInt(16), 0,
                    chunk.getPos().getMinBlockZ() + random.nextInt(16));
            action.accept(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column));
        }
    }

    private static void land(ServerLevel level, Storm storm, BlockPos top) {
        if (!AshPlaces.allows(level, top)) {
            return;
        }
        if (storm.isAshstorm() && AshConfig.EXTINGUISH.get() && (extinguish(level, top) || extinguish(level, top.below()))) {
            return;
        }
        if (AshCrops.landOnField(level, storm, top)) {
            return;
        }
        settle(level, top, AshConfig.maxLayers(storm.tier()));
    }

    private static boolean extinguish(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(BlockStateProperties.LIT) || !state.getValue(BlockStateProperties.LIT)) {
            return false;
        }
        if (state.getBlock() instanceof CampfireBlock) {
            BlockMc.douse(level, pos, state);
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.6F, 1.0F);
            return true;
        }
        if (state.getBlock() instanceof AbstractCandleBlock) {
            AbstractCandleBlock.extinguish(null, state, level, pos);
            return true;
        }
        return false;
    }

    private static void settle(ServerLevel level, BlockPos top, int maxLayers) {
        BlockPos below = top.below();
        BlockState ground = level.getBlockState(below);
        BlockState there = level.getBlockState(top);
        int max = ground.is(BlockTags.LEAVES) ? Math.min(maxLayers, MAX_LAYERS_ON_LEAVES) : maxLayers;
        BlockState layer = AshContent.ashLayer.defaultBlockState();
        if (there.is(AshContent.ashLayer)) {
            int layers = there.getValue(AshLayerBlock.LAYERS);
            if (layers >= max || !there.getValue(AshLayerBlock.NATURAL)) {
                return;
            }
            replace(level, top, there, AshLayerBlock.withLayers(layers + 1));
        } else if (max > 0 && (there.isAir() || isThinSnow(there)) && !isNaturalAsh(ground) && layer.canSurvive(level, top)) {
            level.setBlockAndUpdate(top, layer);
        }
    }

    private static void wash(ServerLevel level, BlockPos top) {
        if (!level.getBiome(top).value().hasPrecipitation()) {
            return;
        }
        BlockState there = level.getBlockState(top);
        if (there.is(AshContent.ashLayer)) {
            if (!there.getValue(AshLayerBlock.NATURAL)) {
                return;
            }
            int layers = there.getValue(AshLayerBlock.LAYERS);
            level.setBlockAndUpdate(top, layers > 1 ? AshLayerBlock.withLayers(layers - 1) : Blocks.AIR.defaultBlockState());
            return;
        }
        BlockPos below = top.below();
        if (isNaturalAsh(level.getBlockState(below))) {
            level.setBlockAndUpdate(below, AshLayerBlock.withLayers(AshLayerBlock.MAX_LAYERS - 1));
        }
    }

    /** Raises anything standing in the ash so it does not get stuck. */
    private static void replace(ServerLevel level, BlockPos pos, BlockState from, BlockState to) {
        Block.pushEntitiesUp(from, to, level, pos);
        level.setBlockAndUpdate(pos, to);
    }

    private static boolean isThinSnow(BlockState state) {
        return state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) == 1;
    }

    /** Grass dies in the dark, so without this every big storm would turn the countryside to dirt. */
    public static boolean isGrassUnderAsh(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.GRASS_BLOCK) && !state.is(Blocks.MYCELIUM)) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        return above.is(AshContent.ashLayer) || isNaturalAsh(above);
    }

    /** Full Ash Blocks left by a storm, as opposed to ones a player built with. */
    static boolean isNaturalAsh(BlockState state) {
        return state.is(AshContent.ashBlock) && state.getValue(AshBlock.NATURAL);
    }
}
