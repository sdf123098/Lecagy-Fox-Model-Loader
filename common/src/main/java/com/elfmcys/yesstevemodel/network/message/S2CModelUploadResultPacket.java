package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.upload.ModelUploadSession;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.network.PacketBuffer;
import net.minecraft.client.Minecraft;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.Objects;

public final class S2CModelUploadResultPacket implements IMessage {
    private long uploadId;
    private byte status;
    private String modelId;
    private long h1;
    private long h2;
    private String message;

    public S2CModelUploadResultPacket() {}

    public S2CModelUploadResultPacket(long uploadId, byte status, String modelId, long h1, long h2, String message) {
        this.uploadId = uploadId;
        this.status = status;
        this.modelId = modelId;
        this.h1 = h1;
        this.h2 = h2;
        this.message = message;
    }

    public long uploadId() { return this.uploadId; }
    public byte status() { return this.status; }
    public String modelId() { return this.modelId; }
    public long h1() { return this.h1; }
    public long h2() { return this.h2; }
    public String message() { return this.message; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarLong(this.uploadId);
        buffer.writeByte(this.status);
        buffer.writeString(this.modelId);
        buffer.writeVarLong(this.h1);
        buffer.writeVarLong(this.h2);
        buffer.writeString(this.message);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.uploadId = buffer.readVarLong();
        this.status = buffer.readByte();
        this.modelId = buffer.readString(32767);
        this.h1 = buffer.readVarLong();
        this.h2 = buffer.readVarLong();
        this.message = buffer.readString(32767);
    }

    @SideOnly(Side.CLIENT)
    private static void handleOnClient(S2CModelUploadResultPacket packet) {
        ModelUploadSession.onResult(packet.uploadId, packet.status, packet.modelId, packet.h1, packet.h2, packet.message);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof S2CModelUploadResultPacket)) return false;
        S2CModelUploadResultPacket that = (S2CModelUploadResultPacket) o;
        return this.uploadId == that.uploadId && this.status == that.status && Objects.equals(this.modelId, that.modelId) && this.h1 == that.h1 && this.h2 == that.h2 && Objects.equals(this.message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uploadId, status, modelId, h1, h2, message);
    }

    @Override
    public String toString() {
        return "S2CModelUploadResultPacket[uploadId=" + uploadId + ", status=" + status + ", modelId=" + modelId + ", h1=" + h1 + ", h2=" + h2 + ", message=" + message + "]";
    }

    public static class Handler implements IMessageHandler<S2CModelUploadResultPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CModelUploadResultPacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                Minecraft.getMinecraft().addScheduledTask(() -> handleOnClient(msg));
            }
            return null;
        }
    }
}
