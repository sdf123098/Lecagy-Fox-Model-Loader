package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SSetStarModelPacket implements IMessage {

    private String modelId;

    private boolean isAdd;

    public C2SSetStarModelPacket() {}

    private C2SSetStarModelPacket(String modelId, boolean isAdd) {
        this.modelId = modelId;
        this.isAdd = isAdd;
    }

    public static C2SSetStarModelPacket add(String modelId) {
        return new C2SSetStarModelPacket(modelId, true);
    }

    public static C2SSetStarModelPacket remove(String modelId) {
        return new C2SSetStarModelPacket(modelId, false);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeString(this.modelId);
        buffer.writeBoolean(this.isAdd);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.modelId = buffer.readString(32767);
        this.isAdd = buffer.readBoolean();
    }

    private static void handleCapability(C2SSetStarModelPacket message, EntityPlayerMP sender) {
        StarModelsCapability.get(sender).ifPresent(cap -> {
            if (message.isAdd) {
                cap.addModel(message.modelId);
            } else {
                cap.removeModel(message.modelId);
            }
        });
    }

    public static class Handler implements IMessageHandler<C2SSetStarModelPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SSetStarModelPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                if (sender != null) {
                    sender.getServerWorld().addScheduledTask(() -> handleCapability(msg, sender));
                }
            }
            return null;
        }
    }
}