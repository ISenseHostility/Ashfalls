package com.ashfalls.forge;

import com.ashfalls.client.StormView;
import com.ashfalls.platform.Mc;
import com.ashfalls.platform.Platform;
import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

final class ForgePlatform implements Platform {
    private static final String NETWORK_VERSION = "2";

    private final SimpleChannel channel = NetworkRegistry.newSimpleChannel(
            Mc.id("main"), () -> NETWORK_VERSION, NETWORK_VERSION::equals, NETWORK_VERSION::equals);

    ForgePlatform() {
        channel.registerMessage(0, StormSync.class, StormSync::write, StormSync::read, (sync, context) -> {
            context.get().enqueueWork(() -> StormView.accept(sync));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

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
        channel.send(PacketDistributor.PLAYER.with(() -> player), sync);
    }
}
