package com.elfmcys.yesstevemodel.client.compat.curios;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;

import java.util.List;
import java.util.Set;

// Curios API not available for 1.12.2 - stubbed out
public class CuriosCompat {

    private static final String MOD_ID = "curios";

    public static void init() {
    }

    public static boolean isLoaded() {
        return false;
    }

    public static boolean hasItemInSlot(EntityLivingBase livingEntity, String str, Set<Item> set) {
        return false;
    }

    public static boolean hasTaggedItemInSlot(EntityLivingBase livingEntity, String str, List<String> list) {
        return false;
    }

    public static boolean hasNoTaggedItemInSlot(EntityLivingBase entity, String str, List<String> list) {
        return false;
    }
}
