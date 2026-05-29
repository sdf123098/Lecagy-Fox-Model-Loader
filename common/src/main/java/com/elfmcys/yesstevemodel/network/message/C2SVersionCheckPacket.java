package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SVersionCheckPacket implements IMessage {

    private String version;

    public C2SVersionCheckPacket() {
        this(NetworkHandler.VERSION);
    }

    public C2SVersionCheckPacket(String version) {
        this.version = version;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeString(this.version);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.version = buffer.readString(32767);
    }

    public static class Handler implements IMessageHandler<C2SVersionCheckPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SVersionCheckPacket msg, MessageContext ctx) {
            EntityPlayerMP sender = ctx.getServerHandler().player;
            if (sender != null && NetworkHandler.setChannelVersion(ctx.getServerHandler().netManager, msg.version)) {
                ServerModelManager.validatePlayerModel(sender);
                ModelInfoCapability.get(sender).ifPresent(cap -> {
                    cap.setMandatory(false);
                    cap.stopAnimation(sender);
                });
                AuthModelsCapability.get(sender).ifPresent(cap -> {
                    NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(cap.getAuthModels()), sender);
                });
                StarModelsCapability.get(sender).ifPresent(cap -> {
                    NetworkHandler.sendToClientPlayer(new S2CSyncStarModelsPacket(cap.getStarModels()), sender);
                });
                ServerModelManager.requestPlayerAuth(sender, null);
            }
            return null;
        }
    }
}