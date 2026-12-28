package com.ashfalls.mixin;

import com.ashfalls.ash.AshExposure;
import com.ashfalls.platform.Mc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Ash Lung weakens natural healing. Potions and other healing are not affected. */
@Mixin(FoodData.class)
abstract class FoodDataMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V"))
    private void ashfalls$healLess(Player player, float amount) {
        player.heal(Mc.hasAshLung(player) ? amount * AshExposure.HEALING : amount);
    }
}
