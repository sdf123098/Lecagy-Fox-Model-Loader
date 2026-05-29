package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class S2CSyncAnimationExpressionPacket implements IMessage {

    private int entityId;

    private FloatArrayList floatData;

    public S2CSyncAnimationExpressionPacket() {}

    public S2CSyncAnimationExpressionPacket(int entityId, FloatArrayList floatData) {
        this.entityId = entityId;
        this.floatData = floatData;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarInt(this.entityId);
        buffer.writeByte(this.floatData.size());
        for (Float floatDatum : this.floatData) {
            buffer.writeFloat(floatDatum);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.entityId = buffer.readVarInt();
        int count = buffer.readByte();
        FloatArrayList floatArrayList = new FloatArrayList(count);
        for (int i = 0; i < count; i++) {
            floatArrayList.add(buffer.readFloat());
        }
        this.floatData = floatArrayList;
    }

    public static void handleCapability(S2CSyncAnimationExpressionPacket message) {
        PlayerCapability.get(Minecraft.getMinecraft().world.getEntityByID(message.entityId)).ifPresent(cap -> cap.executeAnimationExpression(message.floatData));
    }

    public static class Handler implements IMessageHandler<S2CSyncAnimationExpressionPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CSyncAnimationExpressionPacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                Minecraft.getMinecraft().addScheduledTask(() -> handleCapability(msg));
            }
            return null;
        }
    }
}