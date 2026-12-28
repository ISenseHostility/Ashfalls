package com.ashfalls.storm;

import com.ashfalls.AshConfig;
import com.ashfalls.platform.Mc;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;

/**
 * Which biomes ash falls in, as ids or #tags. Sent to players, because their own config may differ from the server's.
 *
 * @param only  the biomes that get ash, or empty for all of them
 * @param never biomes without ash. This wins over the other list.
 */
public record AshBiomes(List<String> only, List<String> never) {
    public static final AshBiomes ALL = new AshBiomes(List.of(), List.of());

    public static AshBiomes fromConfig() {
        return new AshBiomes(AshConfig.BIOMES.get(), AshConfig.EXCLUDED_BIOMES.get());
    }

    public boolean isEverywhere() {
        return only.isEmpty() && never.isEmpty();
    }

    public boolean allows(Holder<Biome> biome) {
        return (only.isEmpty() || matches(biome, only)) && !matches(biome, never);
    }

    private static boolean matches(Holder<Biome> biome, List<String> names) {
        for (String name : names) {
            if (name.startsWith("#") ? Mc.isInBiomeTag(biome, name.substring(1)) : name.equals(Mc.biomeId(biome))) {
                return true;
            }
        }
        return false;
    }

    static AshBiomes read(FriendlyByteBuf buf) {
        return new AshBiomes(readNames(buf), readNames(buf));
    }

    void write(FriendlyByteBuf buf) {
        writeNames(buf, only);
        writeNames(buf, never);
    }

    private static List<String> readNames(FriendlyByteBuf buf) {
        List<String> names = new ArrayList<>();
        for (int left = buf.readVarInt(); left > 0; left--) {
            names.add(buf.readUtf());
        }
        return names;
    }

    private static void writeNames(FriendlyByteBuf buf, List<String> names) {
        buf.writeVarInt(names.size());
        names.forEach(buf::writeUtf);
    }
}
