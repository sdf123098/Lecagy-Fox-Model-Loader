package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.network.NetworkHandler;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SSyncAnimationExpressionPacket implements IMessage {

    private FloatArrayList floatData;

    public C2SSyncAnimationExpressionPacket() {}

    public C2SSyncAnimationExpressionPacket(FloatArrayList floatData) {
        this.floatData = floatData;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeByte(this.floatData.size());
        for (Float floatDatum : this.floatData) {
            buffer.writeFloat(floatDatum);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        int size = buffer.readByte();
        FloatArrayList floatArrayList = new FloatArrayList(size);
        for (int i = 0; i < size; i++) {
            floatArrayList.add(buffer.readFloat());
        }
        this.floatData = floatArrayList;
    }

    public static class Handler implements IMessageHandler<C2SSyncAnimationExpressionPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SSyncAnimationExpressionPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                if (sender != null) {
                    sender.getServerWorld().addScheduledTask(() -> NetworkHandler.sendToTrackingEntityAndSelf(new S2CSyncAnimationExpressionPacket(sender.getEntityId(), msg.floatData), sender));
                }
            }
            return null;
        }
    }
}