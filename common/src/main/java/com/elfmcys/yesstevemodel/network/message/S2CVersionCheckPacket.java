package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraft.client.Minecraft;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class S2CVersionCheckPacket implements IMessage {

    private String version;

    public S2CVersionCheckPacket() {
        this(NetworkHandler.VERSION);
    }

    private S2CVersionCheckPacket(String version) {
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
        if (buffer.readableBytes() > 0) {
            String brand = buffer.readString(32767);
            if (brand.equals("open_ysm:v1")) {
                ClientModelManager.setOysmServer(true);
                ClientModelManager.setAllowUpload(buffer.readBoolean());
            }
        }
    }

    public static class Handler implements IMessageHandler<S2CVersionCheckPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CVersionCheckPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.CLIENT) {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc.getConnection() != null) {
                    if (NetworkHandler.setChannelVersion(mc.getConnection().getNetworkManager(), msg.version)) {
                        mc.addScheduledTask(ClientModelManager::onSyncConnected);
                    }
                    if (NetworkHandler.VERSION.equals(msg.version)) {
                        NetworkHandler.markClientHandshakeComplete();
                    }
                    mc.addScheduledTask(() -> NetworkHandler.sendToServer(new C2SVersionCheckPacket()));
                }
            }
            return null;
        }
    }
}