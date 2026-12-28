package com.ashfalls.mixin;

import com.ashfalls.ash.AshExposure;
import com.ashfalls.platform.Mc;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Ash Lung weakens natural healing. Potions and other healing are not affected. */
@Mixin(FoodData.class)
abstract class FoodDataMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;healNaturally(F)V"))
    private void ashfalls$healLess(ServerPlayer player, float amount) {
        player.healNaturally(Mc.hasAshLung(player) ? amount * AshExposure.HEALING : amount);
    }
}
