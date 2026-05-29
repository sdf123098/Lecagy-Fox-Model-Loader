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

public final class S2CModelUploadStartPacket implements IMessage {
    private long uploadId;
    private byte status;
    private int chunkSize;
    private int maxTotalBytes;
    private int chunksPerTick;
    private String message;

    public S2CModelUploadStartPacket() {}

    public S2CModelUploadStartPacket(long uploadId, byte status, int chunkSize, int maxTotalBytes, int chunksPerTick, String message) {
        this.uploadId = uploadId;
        this.status = status;
        this.chunkSize = chunkSize;
        this.maxTotalBytes = maxTotalBytes;
        this.chunksPerTick = chunksPerTick;
        this.message = message;
    }

    public long uploadId() { return this.uploadId; }
    public byte status() { return this.status; }
    public int chunkSize() { return this.chunkSize; }
    public int maxTotalBytes() { return this.maxTotalBytes; }
    public int chunksPerTick() { return this.chunksPerTick; }
    public String message() { return this.message; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarLong(this.uploadId);
        buffer.writeByte(this.status);
        buffer.writeVarInt(this.chunkSize);
        buffer.writeVarInt(this.maxTotalBytes);
        buffer.writeVarInt(this.chunksPerTick);
        buffer.writeString(this.message);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.uploadId = buffer.readVarLong();
        this.status = buffer.readByte();
        this.chunkSize = buffer.readVarInt();
        this.maxTotalBytes = buffer.readVarInt();
        this.chunksPerTick = buffer.readVarInt();
        this.message = buffer.readString(32767);
    }

    @SideOnly(Side.CLIENT)
    private static void handleOnClient(S2CModelUploadStartPacket packet) {
        ModelUploadSession.onStartAck(packet.uploadId, packet.status, packet.chunkSize, packet.maxTotalBytes, packet.chunksPerTick, packet.message);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof S2CModelUploadStartPacket)) return false;
        S2CModelUploadStartPacket that = (S2CModelUploadStartPacket) o;
        return this.uploadId == that.uploadId && this.status == that.status && this.chunkSize == that.chunkSize && this.maxTotalBytes == that.maxTotalBytes && this.chunksPerTick == that.chunksPerTick && Objects.equals(this.message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uploadId, status, chunkSize, maxTotalBytes, chunksPerTick, message);
    }

    @Override
    public String toString() {
        return "S2CModelUploadStartPacket[uploadId=" + uploadId + ", status=" + status + ", chunkSize=" + chunkSize + ", maxTotalBytes=" + maxTotalBytes + ", chunksPerTick=" + chunksPerTick + ", message=" + message + "]";
    }

    public static class Handler implements IMessageHandler<S2CModelUploadStartPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CModelUploadStartPacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                Minecraft.getMinecraft().addScheduledTask(() -> handleOnClient(msg));
            }
            return null;
        }
    }
}
