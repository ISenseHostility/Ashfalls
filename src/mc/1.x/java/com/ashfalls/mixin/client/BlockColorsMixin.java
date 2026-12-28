package com.ashfalls.mixin.client;

import com.ashfalls.client.AshenFoliage;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spruce and birch leaves have the same colour in every biome, so they are greyed on their own. */
@Mixin(BlockColors.class)
abstract class BlockColorsMixin {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void ashfalls$greyLeaves(CallbackInfoReturnable<BlockColors> info) {
        ashfalls$grey(info.getReturnValue(), FoliageColor.getEvergreenColor(), Blocks.SPRUCE_LEAVES);
        ashfalls$grey(info.getReturnValue(), FoliageColor.getBirchColor(), Blocks.BIRCH_LEAVES);
    }

    @Unique
    private static void ashfalls$grey(BlockColors colors, int color, Block leaves) {
        // Items have no position and keep their colour.
        colors.register((state, level, pos, index) -> pos == null ? color : AshenFoliage.tint(pos, color), leaves);
    }
}
