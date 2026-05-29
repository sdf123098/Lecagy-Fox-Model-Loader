package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.VehicleModelCapability;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.List;
import java.util.Objects;

public final class C2SCompleteFeedbackPacket implements IMessage {
    private FeedbackData feedbackData;

    public C2SCompleteFeedbackPacket() {}

    public C2SCompleteFeedbackPacket(FeedbackData feedbackData) {
        this.feedbackData = feedbackData;
    }

    public FeedbackData feedbackData() { return this.feedbackData; }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        FeedbackData.writeToBuf(this.feedbackData, buffer);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.feedbackData = FeedbackData.readFromBuf(buffer, false);
    }

    public static void handleOnServer(C2SCompleteFeedbackPacket message, WorldServer serverLevel) {
        Entity entity = serverLevel.getEntityByID(message.feedbackData.flags());
        // TODO: Compat removed - no 1.12.2 version (TouhouMaidCompat)
//        if (TouhouMaidCompat.isMaidEntity(entity)) {
//            TouhouMaidCompat.applyFeedback(entity, message.feedbackData);
//        } else
        if (entity instanceof EntityPlayerMP) {
            EntityPlayerMP serverPlayer = (EntityPlayerMP) entity;
            ModelInfoCapability.get(serverPlayer).ifPresent(cap -> {
                cap.applyFeedback(serverPlayer, message.feedbackData);
                if (serverPlayer.getRidingEntity() != null) {
                    List<Entity> passengers = serverPlayer.getRidingEntity().getPassengers();
                    if (!passengers.isEmpty() && passengers.get(0) == serverPlayer) {
                        VehicleModelCapability.get(serverPlayer.getRidingEntity()).ifPresent(vehicleCap -> {
                            cap.getMolangVars().ifPresent(map -> vehicleCap.setModel(cap.getModelId(), map));
                        });
                    }
                }
            });
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof C2SCompleteFeedbackPacket)) return false;
        C2SCompleteFeedbackPacket that = (C2SCompleteFeedbackPacket) o;
        return Objects.equals(this.feedbackData, that.feedbackData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(feedbackData);
    }

    @Override
    public String toString() {
        return "C2SCompleteFeedbackPacket[feedbackData=" + feedbackData + "]";
    }

    public static class Handler implements IMessageHandler<C2SCompleteFeedbackPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SCompleteFeedbackPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER && ctx.getServerHandler() != null) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                sender.getServerWorld().addScheduledTask(() -> handleOnServer(msg, sender.getServerWorld()));
            }
            return null;
        }
    }
}