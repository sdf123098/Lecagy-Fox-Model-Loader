package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.resource.models.ModelProperties;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

public class C2SPlayAnimationPacket implements IMessage {

    private int animationIndex;

    private String category;

    private int entityId;

    public C2SPlayAnimationPacket() {}

    public C2SPlayAnimationPacket(int animationIndex, String category, int entityId) {
        this.animationIndex = animationIndex;
        this.category = category;
        this.entityId = entityId;
    }

    public C2SPlayAnimationPacket(int animationIndex, String category) {
        this(animationIndex, category, -1);
    }

    public static C2SPlayAnimationPacket createDefault() {
        return new C2SPlayAnimationPacket(-1, StringPool.EMPTY);
    }

    public static C2SPlayAnimationPacket createWithIndex(int entityId) {
        return new C2SPlayAnimationPacket(-1, StringPool.EMPTY, entityId);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarInt(this.animationIndex);
        buffer.writeString(this.category);
        buffer.writeVarInt(this.entityId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.animationIndex = buffer.readVarInt();
        this.category = buffer.readString(32767);
        this.entityId = buffer.readVarInt();
    }

    private static void handleCapability(C2SPlayAnimationPacket message, EntityPlayerMP sender) {
        if (message.entityId != -1) {
            Entity entity = sender.getServerWorld().getEntityByID(message.entityId);
            // TODO: Compat removed - no 1.12.2 version (TouhouMaidCompat)
//            if (TouhouMaidCompat.isMaidEntity(entity)) {
//                TouhouMaidCompat.registerAnimationRoulette(entity, message.category, message.animationIndex);
//                return;
//            }
            return;
        }

        ModelInfoCapability.get(sender).ifPresent(modelInfoCap -> {
            if (message.animationIndex == -1) {
                modelInfoCap.stopAnimation(sender);
            } else {
                ServerModelManager.getModelDefinition(modelInfoCap.getModelId()).ifPresent(serverModelCap -> {
                    OrderedStringMap<String, String> extraAnimations;
                    ModelProperties modelProperties = serverModelCap.getLoadedModelData().getModelProperties();
                    Map<String, OrderedStringMap<String, String>> extraAnimationClassify = modelProperties.getExtraAnimationClassify();
                    if (StringUtils.isNotBlank(message.category) && extraAnimationClassify.containsKey(message.category)) {
                        extraAnimations = extraAnimationClassify.get(message.category);
                    } else {
                        extraAnimations = modelProperties.getExtraAnimation();
                    }
                    if (extraAnimations.size() > message.animationIndex) {
                        modelInfoCap.playAnimation(sender, extraAnimations.getKeyAt(message.animationIndex));
                    }
                });
            }
        });
    }

    public static class Handler implements IMessageHandler<C2SPlayAnimationPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SPlayAnimationPacket msg, MessageContext ctx) {
            if (ctx.side == net.minecraftforge.fml.relauncher.Side.SERVER) {
                EntityPlayerMP sender = ctx.getServerHandler().player;
                if (sender != null) {
                    sender.getServerWorld().addScheduledTask(() -> handleCapability(msg, sender));
                }
            }
            return null;
        }
    }
}