package com.ashfalls.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/** Block calls that changed between Minecraft versions. This copy is for 1.20.1 to 26.2. */
public final class BlockMc {
    private BlockMc() {
    }

    /** Muffled footsteps, for ash. */
    public static Properties softSound(Properties properties) {
        return properties.sound(SoundType.POWDER_SNOW);
    }

    public static Properties soilSound(Properties properties) {
        return properties.sound(SoundType.GRAVEL);
    }

    public static Properties cropSound(Properties properties) {
        return properties.sound(SoundType.CROP);
    }

    public static Properties plasterSound(Properties properties) {
        return properties.sound(SoundType.CALCITE);
    }

    /** Sounds like glass, and does not black out the view of someone whose head is in it. */
    public static Properties glass(Properties properties) {
        return properties.sound(SoundType.GLASS).isViewBlocking((state, level, pos) -> false);
    }

    public static Properties copperSound(Properties properties) {
        return properties.sound(SoundType.COPPER);
    }

    public static Properties breaksWhenPushed(Properties properties) {
        return properties.pushReaction(PushReaction.DESTROY);
    }

    /** Drops what was cooking and makes the smoke. Does not change the block. */
    public static void douse(ServerLevel level, BlockPos pos, BlockState campfire) {
        CampfireBlock.dowse(null, level, pos, campfire);
    }
}
