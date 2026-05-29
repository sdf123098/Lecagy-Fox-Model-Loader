package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;

import java.io.IOException;

public final class CommonEvent {

    private CommonEvent() {
    }

    public static void nativeInit() {
        try {
            ServerModelManager.reloadPacks();
        } catch (IOException e) {
            YesSteveModel.LOGGER.error("Failed to reload packs", e);
        }
    }

    public static void onPreInit() {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        NetworkHandler.init();
        nativeInit();
    }
}
