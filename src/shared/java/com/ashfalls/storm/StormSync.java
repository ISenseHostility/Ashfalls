package com.ashfalls.storm;

import net.minecraft.network.FriendlyByteBuf;

/**
 * What a client needs to know about the storm around its player.
 *
 * @param ticksLeft time left in the current phase
 * @param length    full length of the current phase
 * @param wind      direction the wind blows towards, in radians
 * @param inAsh     whether ash falls in the biome the player stands in
 * @param grey      how grey ash has left the grass and leaves, 0 to 1. Lasts well past the storm.
 * @param biomes    where ash falls, and so where plants turn grey
 */
public record StormSync(StormPhase phase, StormTier tier, int ticksLeft, int length, float wind, boolean inAsh,
                        float grey, AshBiomes biomes) {
    public static final StormSync CALM = calm(0, AshBiomes.ALL);

    static StormSync calm(float grey, AshBiomes biomes) {
        return new StormSync(StormPhase.CALM, StormTier.LIGHT, 0, 0, 0, false, grey, biomes);
    }

    /** The same storm one tick later. */
    public StormSync next() {
        return phase == StormPhase.CALM || ticksLeft <= 0 ? this
                : new StormSync(phase, tier, ticksLeft - 1, length, wind, inAsh, grey, biomes);
    }

    public static StormSync read(FriendlyByteBuf buf) {
        return new StormSync(StormPhase.byIndex(buf.readByte()), StormTier.byIndex(buf.readByte()),
                buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readBoolean(), buf.readFloat(), AshBiomes.read(buf));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(phase.ordinal());
        buf.writeByte(tier.ordinal());
        buf.writeVarInt(ticksLeft);
        buf.writeVarInt(length);
        buf.writeFloat(wind);
        buf.writeBoolean(inAsh);
        buf.writeFloat(grey);
        biomes.write(buf);
    }
}
