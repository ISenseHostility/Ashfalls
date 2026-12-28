package com.ashfalls.mixin;

import com.ashfalls.ash.AshFall;
import com.ashfalls.platform.Mc;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormLevel;
import com.ashfalls.storm.StormTicker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements StormLevel {
    @Unique
    private Storm ashfalls$storm;
    @Unique
    private StormTicker ashfalls$ticker;

    @Override
    public Storm ashfalls$storm() {
        if (ashfalls$storm == null) {
            ashfalls$storm = Mc.loadStorm((ServerLevel) (Object) this);
        }
        return ashfalls$storm;
    }

    /** Runs alongside vanilla weather, so it also stops while the game is frozen. */
    @Inject(method = "advanceWeatherCycle", at = @At("TAIL"))
    private void ashfalls$tickStorm(CallbackInfo info) {
        if (ashfalls$ticker == null) {
            ashfalls$ticker = new StormTicker((ServerLevel) (Object) this);
        }
        ashfalls$ticker.tick(ashfalls$storm());
    }

    @Inject(method = "tickChunk", at = @At("HEAD"))
    private void ashfalls$tickAsh(LevelChunk chunk, int randomTickSpeed, CallbackInfo info) {
        if (randomTickSpeed > 0) {
            AshFall.tickChunk((ServerLevel) (Object) this, chunk, ashfalls$storm());
        }
    }
}
