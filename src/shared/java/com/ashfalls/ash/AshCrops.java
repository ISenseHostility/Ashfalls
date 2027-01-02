package com.ashfalls.ash;

import com.ashfalls.AshConfig;
import com.ashfalls.AshContent;
import com.ashfalls.block.AshenFarmlandBlock;
import com.ashfalls.block.WitheredSeed;
import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormLevel;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/** What ash does to farms: growth stops, crops wither, and the soil comes out richer. */
public final class AshCrops {
    private static final Map<Block, Optional<IntegerProperty>> AGE = new ConcurrentHashMap<>();
    /** Set while the extra growth tick runs, so that tick does not grant another one. */
    private static boolean growingExtra;
    /** The crop and fertiliser of the bone meal call that is running, or null. */
    private static Feeding feeding;

    private AshCrops() {
    }

    /**
     * Handles ash landing on farmland.
     *
     * @param top the spot above the ground, which is where a crop would be
     * @return whether this was a field, so no ash layer should form
     */
    static boolean landOnField(ServerLevel level, Storm storm, BlockPos top) {
        BlockPos below = top.below();
        BlockState soil = level.getBlockState(below);
        boolean ashen = soil.is(AshContent.ashenFarmland);
        if (!ashen && !soil.is(Blocks.FARMLAND)) {
            return false;
        }
        if (storm.isAshstorm() && AshConfig.CROP_DAMAGE.get()
                && level.getRandom().nextDouble() < AshConfig.CROP_DAMAGE_CHANCE.get()) {
            damage(level, top);
        }
        if (!ashen || soil.getValue(AshenFarmlandBlock.HARVESTS) < AshenFarmlandBlock.MAX_HARVESTS) {
            level.setBlock(below, AshContent.ashenFarmland.defaultBlockState()
                    .setValue(BlockStateProperties.MOISTURE, soil.getValue(BlockStateProperties.MOISTURE)), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    /** Sets a crop back one stage. A crop with no stage left withers if its seed is known. */
    private static void damage(ServerLevel level, BlockPos pos) {
        BlockState crop = level.getBlockState(pos);
        if (!crop.is(BlockTags.CROPS) || crop.is(AshContent.ASH_RESISTANT_CROPS)
                || crop.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return;
        }
        Optional<IntegerProperty> age = age(crop);
        if (age.isEmpty()) {
            return;
        }
        int stage = crop.getValue(age.get());
        if (stage > Collections.min(age.get().getPossibleValues())) {
            level.setBlock(pos, crop.setValue(age.get(), stage - 1), Block.UPDATE_CLIENTS);
            return;
        }
        WitheredSeed seed = WitheredSeed.of(crop);
        if (seed != null) {
            level.setBlock(pos, AshContent.witheredCrops.defaultBlockState().setValue(WitheredSeed.PROPERTY, seed), Block.UPDATE_ALL);
        }
    }

    /** Whether a crop should skip this growth tick because ash is falling on it. */
    public static boolean isSmothered(ServerLevel level, BlockPos pos, BlockState crop) {
        return AshConfig.CROPS_STOP.get()
                && !crop.is(AshContent.ASH_RESISTANT_CROPS)
                && isAshFallingOn(level, pos);
    }

    private static boolean isAshFallingOn(ServerLevel level, BlockPos pos) {
        return StormLevel.get(level).isActive()
                && AshPlaces.isOpen(level, pos)
                && AshPlaces.allows(level, pos);
    }

    /** Whether a farmer villager may clear this spot. New crops would only wither again while ash still falls on it. */
    public static boolean canFarmerClear(ServerLevel level, BlockPos pos) {
        BlockState crop = level.getBlockState(pos);
        return crop.is(AshContent.witheredCrops)
                && AshConfig.FARMERS_CLEAR.get()
                && crop.getValue(WitheredSeed.PROPERTY).isPlantedByVillagers()
                && !isAshFallingOn(level, pos);
    }

    /** Gives crops on Ashen Farmland their extra growth, and uses up a harvest once they ripen. */
    public static void afterGrowthTick(ServerLevel level, BlockPos pos, BlockState before, RandomSource random) {
        if (growingExtra) {
            return;
        }
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        if (!soil.is(AshContent.ashenFarmland)) {
            return;
        }
        BlockState now = level.getBlockState(pos);
        if (now.is(before.getBlock()) && !isRipe(now) && random.nextDouble() < AshConfig.ASHEN_FARMLAND_BONUS.get()) {
            growingExtra = true;
            try {
                now.randomTick(level, pos, random);
            } finally {
                growingExtra = false;
            }
            now = level.getBlockState(pos);
        }
        spendHarvest(level, below, soil, before, now);
    }

    /** Uses up one harvest of the soil if a crop just became ripe. */
    private static void spendHarvest(ServerLevel level, BlockPos below, BlockState soil, BlockState before, BlockState now) {
        if (!isRipe(before) && now.is(before.getBlock()) && isRipe(now)) {
            int left = soil.getValue(AshenFarmlandBlock.HARVESTS) - 1;
            BlockState next = left > 0
                    ? soil.setValue(AshenFarmlandBlock.HARVESTS, left)
                    : Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, soil.getValue(BlockStateProperties.MOISTURE));
            level.setBlock(below, next, Block.UPDATE_CLIENTS);
        }
    }

    /** Called before bone meal or Potash is used, by a player, a dispenser or a villager. */
    public static void beforeFeeding(ItemStack fertiliser, Level level, BlockPos pos) {
        if (level instanceof ServerLevel) {
            feeding = new Feeding(level.getBlockState(pos), fertiliser.is(AshContent.potash));
        }
    }

    /** Lets Potash work twice on Ashen Farmland, and counts the harvest if the crop is ripe now. */
    public static void afterFeeding(Level level, BlockPos pos, boolean worked) {
        if (!(level instanceof ServerLevel server) || feeding == null) {
            return;
        }
        Feeding fed = feeding;
        feeding = null;
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        if (!worked || !fed.crop.is(BlockTags.CROPS) || !soil.is(AshContent.ashenFarmland)) {
            return;
        }
        BlockState now = level.getBlockState(pos);
        spendHarvest(server, below, soil, fed.crop, now);
        if (fed.potash && now.is(fed.crop.getBlock()) && !isRipe(now)) {
            // Passing bone meal keeps this from repeating.
            BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
        }
    }

    private record Feeding(BlockState crop, boolean potash) {
    }

    /** Lets everything that grows on farmland stand on Ashen Farmland too, with vanilla's light rule for crops. */
    public static boolean standsOnAshenFarmland(BlockState plant, LevelReader level, BlockPos pos) {
        boolean crop = plant.is(BlockTags.CROPS);
        return (crop || plant.is(BlockTags.MAINTAINS_FARMLAND))
                && level.getBlockState(pos.below()).is(AshContent.ashenFarmland)
                && (!crop || level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos));
    }

    private static boolean isRipe(BlockState crop) {
        return age(crop).map(age -> crop.getValue(age).equals(Collections.max(age.getPossibleValues()))).orElse(false);
    }

    private static Optional<IntegerProperty> age(BlockState crop) {
        return AGE.computeIfAbsent(crop.getBlock(), block -> {
            for (Property<?> property : crop.getProperties()) {
                if (property instanceof IntegerProperty number && property.getName().equals("age")) {
                    return Optional.of(number);
                }
            }
            return Optional.empty();
        });
    }
}
