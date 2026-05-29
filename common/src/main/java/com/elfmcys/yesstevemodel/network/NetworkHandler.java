package com.elfmcys.yesstevemodel.network;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.network.message.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class NetworkHandler {

    public static final String VERSION = "2.6.0";

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(YesSteveModel.MOD_ID);

    private static int discriminator = 0;
    private static boolean initialized = false;

    private NetworkHandler() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        // S2C packets (server -> client)
        registerMessage(S2CModelSyncPayload.class, Side.CLIENT);
        registerMessage(S2CExecuteMolangPacket.class, Side.CLIENT);
        registerMessage(S2CSetModelAndTexturePacket.class, Side.CLIENT);
        registerMessage(S2CSyncAuthModelsPacket.class, Side.CLIENT);
        registerMessage(S2CSyncStarModelsPacket.class, Side.CLIENT);
        registerMessage(S2CSyncProjectileModelPacket.class, Side.CLIENT);
        registerMessage(S2CSyncAnimationExpressionPacket.class, Side.CLIENT);
        registerMessage(S2CSyncPlayerStatePacket.class, Side.CLIENT);
        registerMessage(S2CSyncVehicleModelPacket.class, Side.CLIENT);
        registerMessage(S2CVersionCheckPacket.class, Side.CLIENT);
        registerMessage(S2CModelUploadStartPacket.class, Side.CLIENT);
        registerMessage(S2CModelUploadResultPacket.class, Side.CLIENT);

        // C2S packets (client -> server)
        registerMessage(C2SModelSyncPayload.class, Side.SERVER);
        registerMessage(C2SRequestSwitchModelPacket.class, Side.SERVER);
        registerMessage(C2SPlayAnimationPacket.class, Side.SERVER);
        registerMessage(C2SSetStarModelPacket.class, Side.SERVER);
        registerMessage(C2SCompleteFeedbackPacket.class, Side.SERVER);
        registerMessage(C2SRequestExecuteMolangPacket.class, Side.SERVER);
        registerMessage(C2SSyncAnimationExpressionPacket.class, Side.SERVER);
        registerMessage(C2SSwingArmPacket.class, Side.SERVER);
        registerMessage(C2SVersionCheckPacket.class, Side.SERVER);
        registerMessage(C2SModelUploadStartPacket.class, Side.SERVER);
        registerMessage(C2SModelUploadChunkPacket.class, Side.SERVER);
        registerMessage(C2SModelUploadFinishPacket.class, Side.SERVER);
    }

    private static <T extends IMessage> void registerMessage(Class<T> messageType, Side side) {
        // Each message class must have a public static inner class Handler implements IMessageHandler<T, IMessage>
        try {
            Class<?> handlerClass = Class.forName(messageType.getName() + "$Handler");
            CHANNEL.registerMessage(
                    (Class<? extends net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler<T, IMessage>>) handlerClass,
                    messageType,
                    discriminator++,
                    side
            );
        } catch (ClassNotFoundException e) {
            YesSteveModel.LOGGER.error("No Handler inner class found for message: " + messageType.getName());
        }
    }

    public static boolean isPlayerConnected(EntityPlayerMP player) {
        return player != null && player.connection != null && player.connection.netManager != null;
    }

    public static boolean isClientConnected() {
        return net.minecraft.client.Minecraft.getMinecraft().getConnection() != null;
    }

    public static void sendToServer(IMessage message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendToClientPlayer(IMessage message, EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            CHANNEL.sendTo(message, (EntityPlayerMP) player);
        }
    }

    public static void sendToAll(IMessage message) {
        CHANNEL.sendToAll(message);
    }

    public static void sendToTrackingEntity(IMessage message, Entity entity) {
        CHANNEL.sendToAllTracking(message, entity);
    }

    public static void sendToTrackingEntityAndSelf(IMessage message, EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            CHANNEL.sendTo(message, (EntityPlayerMP) player);
        }
        CHANNEL.sendToAllTracking(message, player);
    }

    public static ResourceLocation getChannelId() {
        return new ResourceLocation(YesSteveModel.MOD_ID, "main");
    }

    private static volatile boolean clientHandshakeComplete = false;

    public static boolean setChannelVersion(net.minecraft.network.NetworkManager manager, String version) {
        // In 1.12.2, there is no per-connection channel versioning like in newer versions.
        // We consider the version set successfully and return true if the version matches.
        return VERSION.equals(version);
    }

    public static void markClientHandshakeComplete() {
        clientHandshakeComplete = true;
    }

    public static boolean isClientHandshakeComplete() {
        return clientHandshakeComplete;
    }

    public static boolean isConnectionValid(net.minecraft.network.NetworkManager manager) {
        return manager != null && manager.isChannelOpen() && clientHandshakeComplete;
    }

    public static void resetClientHandshake() {
        clientHandshakeComplete = false;
    }

    public static net.minecraft.network.Packet toServerboundPacket(net.minecraft.network.Packet packet) {
        return packet;
    }
}
