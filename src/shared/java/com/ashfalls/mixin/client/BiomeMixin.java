package com.ashfalls.mixin.client;

import com.ashfalls.client.AshenFoliage;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every renderer asks the biome for plant colours, so greying them here covers all of them, and modded plants too. */
@Mixin(Biome.class)
abstract class BiomeMixin {
    @Inject(method = {"getGrassColor", "getFoliageColor"}, at = @At("RETURN"), cancellable = true)
    private void ashfalls$greyPlants(CallbackInfoReturnable<Integer> info) {
        info.setReturnValue(AshenFoliage.tint((Biome) (Object) this, info.getReturnValue()));
    }
}
