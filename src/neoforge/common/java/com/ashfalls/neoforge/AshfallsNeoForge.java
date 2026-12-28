package com.ashfalls.neoforge;

import com.ashfalls.AshContent;
import com.ashfalls.Ashfalls;
import com.ashfalls.client.StormView;
import com.ashfalls.command.AshfallCommand;
import com.ashfalls.platform.Mc;
import com.ashfalls.platform.Platform;
import com.ashfalls.storm.StormPayload;
import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Ashfalls.ID)
public final class AshfallsNeoForge implements Platform {
    private static final String NETWORK_VERSION = "2";

    public AshfallsNeoForge(IEventBus modBus) {
        Ashfalls.init(this);
        modBus.addListener(AshfallsNeoForge::registerContent);
        modBus.addListener(AshfallsNeoForge::registerPackets);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> AshfallCommand.register(event.getDispatcher()));
    }

    private static void registerContent(RegisterEvent event) {
        fill(event, Registries.BLOCK, AshContent::registerBlocks);
        fill(event, Registries.ITEM, AshContent::registerItems);
        fill(event, Registries.MOB_EFFECT, AshContent::registerEffects);
        fill(event, Registries.CREATIVE_MODE_TAB, AshContent::registerTabs);
    }

    private static <T> void fill(RegisterEvent event, ResourceKey<Registry<T>> registry, Consumer<BiConsumer<String, T>> content) {
        event.register(registry, helper -> content.accept((name, entry) -> helper.register(Mc.id(name), entry)));
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        event.registrar(NETWORK_VERSION).playToClient(StormPayload.TYPE, StormPayload.CODEC,
                (payload, context) -> StormView.accept(payload.storm()));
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
        PacketDistributor.sendToPlayer(player, new StormPayload(sync));
    }
}
