package com.ashfalls.mixin;

import com.ashfalls.AshContent;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Villagers look for their field by its block, so without this farmers stop working once a storm has enriched all of it. */
@Mixin(SecondaryPoiSensor.class)
abstract class SecondaryPoiSensorMixin {
    @ModifyArg(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableSet;contains(Ljava/lang/Object;)Z", remap = false))
    private Object ashfalls$findAshenFarmland(Object block) {
        return block == AshContent.ashenFarmland ? Blocks.FARMLAND : block;
    }
}
