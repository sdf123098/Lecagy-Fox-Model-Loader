package com.elfmcys.yesstevemodel.client.event;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;

public class ShieldBlockCooldownEvent {

    public static final String TAG_KEY = "ysm$shield_block_cooldown";

    private ShieldBlockCooldownEvent() {
    }

    public static void onShieldBlock(EntityLivingBase entity) {
        entity.getEntityData().setInteger(TAG_KEY, 5);
    }

    public static void onLivingTick(EntityLivingBase entity) {
        NBTTagCompound data = entity.getEntityData();
        if (data.hasKey(TAG_KEY)) {
            int i = data.getInteger(TAG_KEY);
            if (i > 0) {
                data.setInteger(TAG_KEY, i - 1);
            } else {
                data.removeTag(TAG_KEY);
            }
        }
    }

    public static boolean isOnCooldown(EntityLivingBase livingEntity) {
        return livingEntity.getEntityData().hasKey(TAG_KEY);
    }
}
