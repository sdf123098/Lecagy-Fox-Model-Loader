package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.nio.ByteBuffer;

public class C2SModelSyncPayload implements IMessage {

    private ByteBuffer data;

    public C2SModelSyncPayload() {}

    public C2SModelSyncPayload(ByteBuffer data) {
        this.data = data;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBytes(this.data);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.data = ByteBuffer.allocateDirect(buf.readableBytes());
        buf.readBytes(this.data);
        ((java.nio.Buffer) this.data).flip();
    }

    public static class Handler implements IMessageHandler<C2SModelSyncPayload, IMessage> {
        @Override
        public IMessage onMessage(C2SModelSyncPayload msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER && ctx.getServerHandler() != null) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                ServerModelManager.nativeSendModelData(sender.getUniqueID(), msg.data);
            }
            return null;
        }
    }
}
