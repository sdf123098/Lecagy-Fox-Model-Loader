package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SRequestExecuteMolangPacket implements IMessage {

    private String animationName;

    private int entityId;

    public C2SRequestExecuteMolangPacket() {}

    public C2SRequestExecuteMolangPacket(String str, int i) {
        this.animationName = str;
        this.entityId = i;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeString(this.animationName);
        buffer.writeVarInt(this.entityId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.animationName = buffer.readString(32767);
        this.entityId = buffer.readVarInt();
    }

    public static void handleOnServer(C2SRequestExecuteMolangPacket message, EntityPlayerMP sender) {
        Entity entity;
        if (sender == null || sender.isDead || (entity = sender.world.getEntityByID(message.entityId)) == null) {
            return;
        }
        NetworkHandler.sendToTrackingEntity(new S2CExecuteMolangPacket(message.entityId, message.animationName), entity);
    }

    public static class Handler implements IMessageHandler<C2SRequestExecuteMolangPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SRequestExecuteMolangPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                sender.getServerWorld().addScheduledTask(() -> handleOnServer(msg, sender));
            }
            return null;
        }
    }
}