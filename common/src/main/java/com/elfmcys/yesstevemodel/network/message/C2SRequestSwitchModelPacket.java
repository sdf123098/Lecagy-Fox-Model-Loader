package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SRequestSwitchModelPacket implements IMessage {

    private String modelId;

    private String textureId;

    public C2SRequestSwitchModelPacket() {}

    public C2SRequestSwitchModelPacket(String modelId, String textureId) {
        this.modelId = modelId;
        this.textureId = textureId;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeString(this.modelId);
        buffer.writeString(this.textureId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.modelId = buffer.readString(32767);
        this.textureId = buffer.readString(32767);
    }

    private static void handleCapability(C2SRequestSwitchModelPacket message, EntityPlayerMP sender) {
        ModelInfoCapability.get(sender).ifPresent(cap -> {
            AuthModelsCapability.get(sender).ifPresent(cap2 -> {
                String str = message.modelId;
                if (!ServerModelManager.getServerModelInfo().containsKey(str) || ((ServerModelManager.getAuthModels().contains(str) && !cap2.containsModel(message.modelId)) || !ServerModelManager.getServerModelInfo().get(str).getModelInfo().getTextures().contains(message.textureId))) {
                    cap.resetToDefault();
                } else {
                    cap.setModelAndTexture(message.modelId, message.textureId);
                }
                cap.stopAnimation(sender);
            });
        });
    }

    public static class Handler implements IMessageHandler<C2SRequestSwitchModelPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SRequestSwitchModelPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                if (sender != null && ServerConfig.CAN_SWITCH_MODEL) {
                    sender.getServerWorld().addScheduledTask(() -> handleCapability(msg, sender));
                }
            }
            return null;
        }
    }
}