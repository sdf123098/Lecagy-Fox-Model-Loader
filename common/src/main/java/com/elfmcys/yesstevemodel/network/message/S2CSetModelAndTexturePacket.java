package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.event.EntityJoinCallbackEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.Entity;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class S2CSetModelAndTexturePacket implements IMessage {

    private int entityId;

    private String modelId;

    private String textureId;

    private boolean disabled;

    private S2CSyncPlayerStatePacket entityModelSync;

    public S2CSetModelAndTexturePacket() {}

    public S2CSetModelAndTexturePacket(int entityId, String modelId, String textureId, boolean disabled, S2CSyncPlayerStatePacket playerState) {
        this.entityId = entityId;
        this.modelId = modelId;
        this.textureId = textureId;
        this.entityModelSync = playerState;
        this.disabled = disabled;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarInt(this.entityId);
        buffer.writeString(this.modelId);
        buffer.writeString(this.textureId);
        buffer.writeBoolean(this.disabled);
        this.entityModelSync.toBytes(buf);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.entityId = buffer.readVarInt();
        this.modelId = buffer.readString(32767);
        this.textureId = buffer.readString(32767);
        this.disabled = buffer.readBoolean();
        this.entityModelSync = new S2CSyncPlayerStatePacket();
        this.entityModelSync.fromBytes(buf);
    }

    @SideOnly(Side.CLIENT)
    public static void applyOnClient(Entity entity, S2CSetModelAndTexturePacket other) {
        PlayerCapability.get(entity).ifPresent(cap -> {
            cap.initModelWithTexture(other.modelId, other.textureId);
            cap.setForceDisabled(other.disabled);
            S2CSyncPlayerStatePacket.handleCapability(entity, other.entityModelSync);
        });
    }

    public static class Handler implements IMessageHandler<S2CSetModelAndTexturePacket, IMessage> {
        @Override
        public IMessage onMessage(S2CSetModelAndTexturePacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                EntityJoinCallbackEvent.addCallback(msg.entityId, entity -> applyOnClient(entity, msg));
            }
            return null;
        }
    }
}