package com.ashfalls.platform;

import com.ashfalls.storm.StormSync;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

/** The few things that differ between Fabric, Forge and NeoForge at runtime. */
public interface Platform {
    Path configDir();

    CreativeModeTab.Builder creativeTab();

    void sendStorm(ServerPlayer player, StormSync sync);
}
