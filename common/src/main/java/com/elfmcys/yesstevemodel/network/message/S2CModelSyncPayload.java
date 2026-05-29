package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import net.minecraft.network.PacketBuffer;
import net.minecraft.client.Minecraft;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.nio.ByteBuffer;

public class S2CModelSyncPayload implements IMessage {

    private ByteBuffer data;

    public S2CModelSyncPayload() {}

    public S2CModelSyncPayload(ByteBuffer data) {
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

    public static class Handler implements IMessageHandler<S2CModelSyncPayload, IMessage> {
        @Override
        public IMessage onMessage(S2CModelSyncPayload msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.CLIENT) {
                ClientModelManager.startSync(ctx.getClientHandler().getNetworkManager(), msg.data);
            }
            return null;
        }
    }
}
