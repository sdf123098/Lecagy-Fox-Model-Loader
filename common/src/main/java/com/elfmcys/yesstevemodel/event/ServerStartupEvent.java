package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;

public final class ServerStartupEvent {

    private ServerStartupEvent() {
    }

    public static void onServerAboutToStart(FMLServerAboutToStartEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerModelManager.loadModels(result -> {
            if (!result.isSuccess()) {
                server.addScheduledTask(() -> {
                    throw new RuntimeException("YSM Loading Failed: " + result.getErrorMessage());
                });
            }
        }, null);
    }
}
