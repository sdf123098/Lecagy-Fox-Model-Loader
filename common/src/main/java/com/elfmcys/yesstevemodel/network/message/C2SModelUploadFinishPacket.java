package com.elfmcys.yesstevemodel.network.message;

import net.minecraft.network.PacketBuffer;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.Objects;

public final class C2SModelUploadFinishPacket implements IMessage {
    private long uploadId;

    public C2SModelUploadFinishPacket() {}

    public C2SModelUploadFinishPacket(long uploadId) {
        this.uploadId = uploadId;
    }

    public long uploadId() { return this.uploadId; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarLong(this.uploadId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.uploadId = buffer.readVarLong();
    }

    public static class Handler implements IMessageHandler<C2SModelUploadFinishPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SModelUploadFinishPacket msg, MessageContext ctx) {
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof C2SModelUploadFinishPacket)) return false;
        C2SModelUploadFinishPacket that = (C2SModelUploadFinishPacket) o;
        return this.uploadId == that.uploadId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uploadId);
    }

    @Override
    public String toString() {
        return "C2SModelUploadFinishPacket[uploadId=" + uploadId + "]";
    }
}
