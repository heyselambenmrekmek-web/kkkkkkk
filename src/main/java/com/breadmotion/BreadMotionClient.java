package com.breadmotion;

import com.breadmotion.client.config.BreadMotionConfig;
import net.fabricmc.api.ClientModInitializer;

public final class BreadMotionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BreadMotionConfig.load();
        System.getLogger("BreadMotion").log(System.Logger.Level.INFO,
                "Bread Motion 0.1.0 initialized. First-person everyday-item animations are enabled.");
    }
}
