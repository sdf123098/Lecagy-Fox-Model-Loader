package com.elfmcys.yesstevemodel.network.message;

import net.minecraft.network.PacketBuffer;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.Arrays;
import java.util.Objects;

public final class C2SModelUploadChunkPacket implements IMessage {
    private long uploadId;
    private int offset;
    private byte[] data;

    public C2SModelUploadChunkPacket() {}

    public C2SModelUploadChunkPacket(long uploadId, int offset, byte[] data) {
        this.uploadId = uploadId;
        this.offset = offset;
        this.data = data;
    }

    public long uploadId() { return this.uploadId; }
    public int offset() { return this.offset; }
    public byte[] data() { return this.data; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarLong(this.uploadId);
        buffer.writeVarInt(this.offset);
        buffer.writeByteArray(this.data);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.uploadId = buffer.readVarLong();
        this.offset = buffer.readVarInt();
        this.data = buffer.readByteArray();
    }

    public static class Handler implements IMessageHandler<C2SModelUploadChunkPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SModelUploadChunkPacket msg, MessageContext ctx) {
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof C2SModelUploadChunkPacket)) return false;
        C2SModelUploadChunkPacket that = (C2SModelUploadChunkPacket) o;
        return this.uploadId == that.uploadId && this.offset == that.offset && Arrays.equals(this.data, that.data);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(uploadId, offset);
        result = 31 * result + Arrays.hashCode(data);
        return result;
    }

    @Override
    public String toString() {
        return "C2SModelUploadChunkPacket[uploadId=" + uploadId + ", offset=" + offset + ", data=" + Arrays.toString(data) + "]";
    }
}
