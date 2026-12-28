package com.ashfalls.fabric;

import com.ashfalls.platform.Mc;
import com.ashfalls.platform.Platform;
import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

final class FabricPlatform implements Platform {
    static final String STORM_PACKET = "storm";

    /** Packets need no registration on the server side in this version. */
    void registerPackets() {
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public CreativeModeTab.Builder creativeTab() {
        return FabricItemGroup.builder();
    }

    @Override
    public void sendStorm(ServerPlayer player, StormSync sync) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        sync.write(buf);
        ServerPlayNetworking.send(player, Mc.id(STORM_PACKET), buf);
    }
}
