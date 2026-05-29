package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

public final class ClientPlayerJoinNotification {

    private static boolean notified = false;

    private ClientPlayerJoinNotification() {
    }

    public static void register() {
        // TODO: Register with MinecraftForge.EVENT_BUS and use @SubscribeEvent on ClientConnectedToServerEvent
        // TODO: Register with MinecraftForge.EVENT_BUS and use @SubscribeEvent on ClientDisconnectionFromServerEvent
    }

    private static void onPlayerJoin(EntityPlayerSP player) {
        if (notified) {
            return;
        }
        ClientModelManager.runPendingModelCallback();
        notified = true;
        if (!YesSteveModel.isAvailable()) {
            YesSteveModel.sendUnavailableMessage();
            return;
        }
        if (Minecraft.getMinecraft().isSingleplayer()) {
            return;
        }
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(60000L);
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
                    if (localPlayer != null && localPlayer.connection.getNetworkManager().isChannelOpen() && !NetworkHandler.isConnectionValid(localPlayer.connection.getNetworkManager())) {
                        localPlayer.sendMessage(new TextComponentTranslation("message.yes_steve_model.client.server_not_found"));
                    }
                });
            } catch (InterruptedException ignored) {
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private static void onPlayerQuit(EntityPlayerSP player) {
        if (notified) {
            notified = false;
            if (!YesSteveModel.isAvailable()) {
                return;
            }
            ClientModelManager.resetSync();
        }
    }
}