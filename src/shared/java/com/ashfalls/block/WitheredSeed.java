package com.ashfalls.block;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Which crop withered, so the right seed drops. */
public enum WitheredSeed implements StringRepresentable {
    WHEAT(Blocks.WHEAT),
    CARROTS(Blocks.CARROTS),
    POTATOES(Blocks.POTATOES),
    BEETROOTS(Blocks.BEETROOTS),
    MELON(Blocks.MELON_STEM),
    PUMPKIN(Blocks.PUMPKIN_STEM);

    public static final EnumProperty<WitheredSeed> PROPERTY = EnumProperty.create("seed", WitheredSeed.class);

    private final Block crop;

    WitheredSeed(Block crop) {
        this.crop = crop;
    }

    /** Null for crops from other mods. Those stop at their first stage instead of withering, so no seed is lost. */
    public static WitheredSeed of(BlockState state) {
        for (WitheredSeed seed : values()) {
            if (state.is(seed.crop)) {
                return seed;
            }
        }
        return null;
    }

    /** Villagers never plant stems, so clearing those would empty the field for good. */
    public boolean isPlantedByVillagers() {
        return crop instanceof CropBlock;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
