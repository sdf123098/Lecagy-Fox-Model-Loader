package com.elfmcys.yesstevemodel.network.message;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumHand;
import net.minecraft.potion.PotionUtils;
import net.minecraft.init.MobEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class C2SSwingArmPacket implements IMessage {

    private EnumHand hand;

    public C2SSwingArmPacket() {}

    public C2SSwingArmPacket(EnumHand hand) {
        this.hand = hand;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeEnumValue(this.hand);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.hand = buffer.readEnumValue(EnumHand.class);
    }

    public static void processSwingArm(C2SSwingArmPacket message, EntityPlayerMP sender) {
        EnumHand interactionHand = message.hand;
        ItemStack itemInHand = sender.getHeldItem(interactionHand);
        if (!sender.isSwingInProgress || sender.swingProgress >= getSwingDuration(sender) / 2 || sender.swingProgressInt < 0) {
            sender.swingProgressInt = -1;
            sender.isSwingInProgress = true;
            sender.swingingHand = interactionHand;
            if (sender.world instanceof WorldServer) {
                net.minecraft.network.play.server.SPacketAnimation pkt = new net.minecraft.network.play.server.SPacketAnimation(sender, interactionHand == EnumHand.MAIN_HAND ? 0 : 3);
                for (net.minecraft.entity.player.EntityPlayer nearbyPlayer : ((WorldServer) sender.world).getPlayers(net.minecraft.entity.player.EntityPlayer.class, p -> p != sender && p.getDistanceSq(sender) < 64.0D * 64.0D)) {
                    ((EntityPlayerMP) nearbyPlayer).connection.sendPacket(pkt);
                }
            }
        }
    }
    private static int getSwingDuration(EntityLivingBase entity) {
        if (entity.isPotionActive(MobEffects.HASTE)) {
            return 6 - (1 + entity.getActivePotionEffect(MobEffects.HASTE).getAmplifier());
        }
        if (entity.isPotionActive(MobEffects.MINING_FATIGUE)) {
            return 6 + ((1 + entity.getActivePotionEffect(MobEffects.MINING_FATIGUE).getAmplifier()) * 2);
        }
        return 6;
    }

    public static class Handler implements IMessageHandler<C2SSwingArmPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SSwingArmPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                if (sender != null) {
                    sender.getServerWorld().addScheduledTask(() -> processSwingArm(msg, sender));
                }
            }
            return null;
        }
    }
}