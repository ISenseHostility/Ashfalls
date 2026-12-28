package com.ashfalls.mixin.client;

import com.ashfalls.client.GreyLeaves;
import java.util.List;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spruce and birch leaves have the same colour in every biome, so they are greyed on their own. */
@Mixin(BlockColors.class)
abstract class BlockColorsMixin {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void ashfalls$greyLeaves(CallbackInfoReturnable<BlockColors> info) {
        BlockColors colors = info.getReturnValue();
        for (Block leaves : List.of(Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES)) {
            BlockTintSource vanilla = colors.getTintSource(leaves.defaultBlockState(), 0);
            if (vanilla != null) {
                colors.register(List.of(new GreyLeaves(vanilla)), leaves);
            }
        }
    }
}
