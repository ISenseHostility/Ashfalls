package com.ashfalls.mixin;

import com.ashfalls.ash.AshCrops;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge sends every use of bone meal and Potash on a plant through its own method. */
@Mixin(BoneMealItem.class)
abstract class BoneMealItemMixin {
    @Inject(method = "applyBonemeal", at = @At("HEAD"), remap = false)
    private static void ashfalls$before(ItemStack stack, Level level, BlockPos pos, Player player, CallbackInfoReturnable<Boolean> info) {
        AshCrops.beforeFeeding(stack, level, pos);
    }

    @Inject(method = "applyBonemeal", at = @At("RETURN"), remap = false)
    private static void ashfalls$after(ItemStack stack, Level level, BlockPos pos, Player player, CallbackInfoReturnable<Boolean> info) {
        AshCrops.afterFeeding(level, pos, info.getReturnValue());
    }
}
