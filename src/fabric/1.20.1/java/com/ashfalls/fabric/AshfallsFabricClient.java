package com.ashfalls.fabric;

import com.ashfalls.AshContent;
import com.ashfalls.client.StormView;
import com.ashfalls.platform.Mc;
import com.ashfalls.storm.StormSync;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.RenderType;

public final class AshfallsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(AshContent.witheredCrops, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), AshContent.smokedGlass, AshContent.smokedGlassPane);
        ClientPlayNetworking.registerGlobalReceiver(Mc.id(FabricPlatform.STORM_PACKET), (client, handler, buf, sender) -> {
            StormSync sync = StormSync.read(buf);
            client.execute(() -> StormView.accept(sync));
        });
    }
}
