package com.elfmcys.yesstevemodel.network.message;

import net.minecraft.network.PacketBuffer;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.Objects;

public final class C2SModelUploadStartPacket implements IMessage {
    private String modelId;
    private int totalBytes;
    private String sha256;

    public C2SModelUploadStartPacket() {}

    public C2SModelUploadStartPacket(String modelId, int totalBytes, String sha256) {
        this.modelId = modelId;
        this.totalBytes = totalBytes;
        this.sha256 = sha256;
    }

    public String modelId() { return this.modelId; }
    public int totalBytes() { return this.totalBytes; }
    public String sha256() { return this.sha256; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeString(this.modelId);
        buffer.writeVarInt(this.totalBytes);
        buffer.writeString(this.sha256);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.modelId = buffer.readString(32767);
        this.totalBytes = buffer.readVarInt();
        this.sha256 = buffer.readString(32767);
    }

    public static class Handler implements IMessageHandler<C2SModelUploadStartPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SModelUploadStartPacket msg, MessageContext ctx) {
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof C2SModelUploadStartPacket)) return false;
        C2SModelUploadStartPacket that = (C2SModelUploadStartPacket) o;
        return this.totalBytes == that.totalBytes && Objects.equals(this.modelId, that.modelId) && Objects.equals(this.sha256, that.sha256);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelId, totalBytes, sha256);
    }

    @Override
    public String toString() {
        return "C2SModelUploadStartPacket[modelId=" + modelId + ", totalBytes=" + totalBytes + ", sha256=" + sha256 + "]";
    }
}
