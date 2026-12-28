package com.ashfalls.forge;

import com.ashfalls.client.StormView;
import com.ashfalls.platform.Mc;
import com.ashfalls.platform.Platform;
import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

final class ForgePlatform implements Platform {
    private static final int NETWORK_VERSION = 2;

    private final SimpleChannel channel = ChannelBuilder.named(Mc.id("main")).networkProtocolVersion(NETWORK_VERSION).simpleChannel()
            .messageBuilder(StormSync.class, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((sync, buf) -> sync.write(buf))
            .decoder(buf -> StormSync.read(buf))
            .consumerMainThread((sync, context) -> StormView.accept(sync))
            .add()
            .build();

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public CreativeModeTab.Builder creativeTab() {
        return CreativeModeTab.builder();
    }

    @Override
    public void sendStorm(ServerPlayer player, StormSync sync) {
        channel.send(sync, PacketDistributor.PLAYER.with(player));
    }
}
