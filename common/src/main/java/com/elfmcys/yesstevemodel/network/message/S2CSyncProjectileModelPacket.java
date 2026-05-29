package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.event.EntityJoinCallbackEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.Entity;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class S2CSyncProjectileModelPacket implements IMessage {

    private int entityId;

    private ProjectileModelCapability capability;

    private Int2FloatOpenHashMap floatMap;

    public S2CSyncProjectileModelPacket() {}

    public S2CSyncProjectileModelPacket(int entityId, ProjectileModelCapability capability, Int2FloatOpenHashMap floatMap) {
        this.entityId = entityId;
        this.capability = capability;
        this.floatMap = floatMap;
    }

    public S2CSyncProjectileModelPacket(int entityId, ProjectileModelCapability capability) {
        this(entityId, capability, new Int2FloatOpenHashMap());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        buffer.writeVarInt(this.entityId);
        buffer.writeCompoundTag(this.capability.serializeNBT());
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer buffer = new PacketBuffer(buf);
        this.entityId = buffer.readVarInt();
        NBTTagCompound nbt;
        try {
            nbt = buffer.readCompoundTag();
        } catch (java.io.IOException e) {
            nbt = null;
        }
        ProjectileModelCapability cap = new ProjectileModelCapability();
        if (nbt != null) {
            cap.deserializeNBT(nbt);
        }
        Object2FloatOpenHashMap<String> objectMap = cap.getMolangVars();
        Int2FloatOpenHashMap floatMap = new Int2FloatOpenHashMap();
        objectMap.object2FloatEntrySet().forEach(entry -> floatMap.put(StringPool.computeIfAbsent(entry.getKey()), entry.getFloatValue()));
        this.capability = cap;
        this.floatMap = floatMap;
    }

    @SideOnly(Side.CLIENT)
    public static void handleCapability(Entity entity, ProjectileModelCapability capability, Int2FloatOpenHashMap floatMap) {
        ProjectileCapability.get(entity).ifPresent(projectileCapability -> {
            projectileCapability.updateModelId(capability.getOwnerModelId());
            projectileCapability.setFloatProperties(floatMap);
        });
    }

    public static class Handler implements IMessageHandler<S2CSyncProjectileModelPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CSyncProjectileModelPacket msg, MessageContext ctx) {
            if (ctx.side == Side.CLIENT) {
                EntityJoinCallbackEvent.addCallback(msg.entityId, entity -> handleCapability(entity, msg.capability, msg.floatMap));
            }
            return null;
        }
    }
}