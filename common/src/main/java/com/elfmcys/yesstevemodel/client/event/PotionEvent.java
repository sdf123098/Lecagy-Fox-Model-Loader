package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.entity.EntityLivingBase;

public class PotionEvent {

    private PotionEvent() {
    }

    public static void onEffectAdded(EntityLivingBase entity, Potion effect, int amplifier) {
        if (!YesSteveModel.isAvailable() || entity.world.isRemote) {
            return;
        }
        if (entity instanceof EntityPlayerMP && effect != null) {
            EntityPlayerMP serverPlayer = (EntityPlayerMP) entity;
            ModelInfoCapability.get(serverPlayer).ifPresent(cap -> cap.getAnimSync().syncEffectAdded(serverPlayer, effect, amplifier + 1));
        }
    }

    public static void onEffectRemoved(EntityLivingBase entity, Potion effect) {
        if (!YesSteveModel.isAvailable() || entity.world.isRemote) {
            return;
        }
        if (entity instanceof EntityPlayerMP && effect != null) {
            EntityPlayerMP serverPlayer = (EntityPlayerMP) entity;
            ModelInfoCapability.get(serverPlayer).ifPresent(cap -> cap.getAnimSync().syncEffectRemoved(serverPlayer, effect));
        }
    }
}
