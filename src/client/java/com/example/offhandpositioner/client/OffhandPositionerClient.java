package com.example.offhandpositioner.client;

import net.fabricmc.api.ClientModInitializer;

public final class OffhandPositionerClient implements ClientModInitializer {
    public static PositionConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = PositionConfig.load();
    }
}
