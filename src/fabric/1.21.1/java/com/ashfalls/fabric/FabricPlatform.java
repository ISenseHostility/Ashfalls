package com.ashfalls.fabric;

import com.ashfalls.platform.Platform;
import com.ashfalls.storm.StormPayload;
import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

final class FabricPlatform implements Platform {
    void registerPackets() {
        PayloadTypeRegistry.playS2C().register(StormPayload.TYPE, StormPayload.CODEC);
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
        ServerPlayNetworking.send(player, new StormPayload(sync));
    }
}
