package com.ashfalls.fabric;

import com.ashfalls.AshContent;
import com.ashfalls.Ashfalls;
import com.ashfalls.command.AshfallCommand;
import com.ashfalls.platform.Mc;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class AshfallsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricPlatform platform = new FabricPlatform();
        Ashfalls.init(platform);
        platform.registerPackets();
        AshContent.registerBlocks((name, block) -> Registry.register(BuiltInRegistries.BLOCK, Mc.id(name), block));
        AshContent.registerItems((name, item) -> Registry.register(BuiltInRegistries.ITEM, Mc.id(name), item));
        AshContent.registerEffects((name, effect) -> Registry.register(BuiltInRegistries.MOB_EFFECT, Mc.id(name), effect));
        AshContent.registerTabs((name, tab) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Mc.id(name), tab));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> AshfallCommand.register(dispatcher));
    }
}
