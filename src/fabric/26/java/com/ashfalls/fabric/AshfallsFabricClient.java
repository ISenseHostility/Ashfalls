package com.ashfalls.fabric;

import com.ashfalls.client.StormView;
import com.ashfalls.storm.StormPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class AshfallsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StormPayload.TYPE, (payload, context) -> StormView.accept(payload.storm()));
    }
}
