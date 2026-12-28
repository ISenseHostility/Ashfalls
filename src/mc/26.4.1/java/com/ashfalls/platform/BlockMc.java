package com.ashfalls.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/** Block calls that changed between Minecraft versions. This copy is for 26.4.1. */
public final class BlockMc {
    private BlockMc() {
    }

    /** Muffled footsteps, for ash. */
    public static Properties softSound(Properties properties) {
        return properties.sound(BlockSoundSets.POWDER_SNOW);
    }

    public static Properties soilSound(Properties properties) {
        return properties.sound(BlockSoundSets.GRAVEL);
    }

    public static Properties cropSound(Properties properties) {
        return properties.sound(BlockSoundSets.CROP);
    }

    public static Properties plasterSound(Properties properties) {
        return properties.sound(BlockSoundSets.CALCITE);
    }

    /** Sounds like glass. Whether it blocks the view follows from isSuffocating in this version. */
    public static Properties glass(Properties properties) {
        return properties.sound(BlockSoundSets.GLASS);
    }

    public static Properties copperSound(Properties properties) {
        return properties.sound(BlockSoundSets.COPPER);
    }

    public static Properties breaksWhenPushed(Properties properties) {
        return properties.pushReaction(PushReaction.POPPED);
    }

    /** Drops what was cooking and makes the smoke. Does not change the block. */
    public static void douse(ServerLevel level, BlockPos pos, BlockState campfire) {
        CampfireBlock.douse(null, level, pos, campfire);
    }
}
