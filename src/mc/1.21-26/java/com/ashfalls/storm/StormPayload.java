package com.ashfalls.storm;

import com.ashfalls.platform.Mc;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Network packet that carries a {@link StormSync} to a player. */
public record StormPayload(StormSync storm) implements CustomPacketPayload {
    public static final Type<StormPayload> TYPE = new Type<>(Mc.id("storm"));
    public static final StreamCodec<FriendlyByteBuf, StormPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> payload.storm.write(buf), buf -> new StormPayload(StormSync.read(buf)));

    @Override
    public Type<StormPayload> type() {
        return TYPE;
    }
}
