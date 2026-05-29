package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.elfmcys.yesstevemodel.geckolib3.resource.GeckoLibCache;
import com.elfmcys.yesstevemodel.molang.parser.ParseException;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class S2CExecuteMolangPacket implements IMessage {

    private int[] entityIds;

    private String expression;

    public S2CExecuteMolangPacket() {}

    public S2CExecuteMolangPacket(int entityIds, String expression) {
        this.entityIds = new int[]{entityIds};
        this.expression = expression;
    }

    public S2CExecuteMolangPacket(int[] entityIds, String expression) {
        this.entityIds = entityIds;
        this.expression = expression;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarIntArray(this.entityIds);
        buffer.writeString(this.expression);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.entityIds = buffer.readVarIntArray();
        this.expression = buffer.readString(32767);
    }

    @SideOnly(Side.CLIENT)
    public static void handleCapability(S2CExecuteMolangPacket message) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.world == null) {
            return;
        }
        for (int i : message.entityIds) {
            Entity entity = minecraft.world.getEntityByID(i);
            if (entity instanceof EntityPlayer) {
                PlayerCapability.get(entity).ifPresent(cap -> {
                    try {
                        cap.executeExpression(GeckoLibCache.parseSimpleExpression(message.expression), true, false, null);
                    } catch (ParseException e) {
                        YesSteveModel.LOGGER.error("Failed to execute molang " + message.expression, e);
                    }
                });
            // TODO: Compat removed - no 1.12.2 version (TouhouMaidCompat)
//            } else if (TouhouMaidCompat.isMaidEntity(entity)) {
//                TouhouMaidCompat.playMaidAnimation(entity, message.expression);
            }
        }
    }

    public static class Handler implements IMessageHandler<S2CExecuteMolangPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CExecuteMolangPacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                Minecraft.getMinecraft().addScheduledTask(() -> handleCapability(msg));
            }
            return null;
        }
    }
}