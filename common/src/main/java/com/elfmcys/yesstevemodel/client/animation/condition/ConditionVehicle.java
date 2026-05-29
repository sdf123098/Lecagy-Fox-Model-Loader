package com.elfmcys.yesstevemodel.client.animation.condition;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;

public class ConditionVehicle {

    private static final String EMPTY = "";

    private final ObjectOpenHashSet<ResourceLocation> idTest = new ObjectOpenHashSet<>();

    private final String idPre;

    public ConditionVehicle() {
        this.idPre = "vehicle$";
    }

    public void addTest(String name) {
        int preSize = this.idPre.length();
        if (name.length() <= preSize) {
            return;
        }
        String strSubstring = name.substring(preSize);
        if (name.startsWith(this.idPre)) {
            try {
                this.idTest.add(new ResourceLocation(strSubstring));
            } catch (Exception e) {
                /* Invalid resource location */
            }
        }
        // Tag tests not supported in 1.12.2 (no TagKey system)
    }

    public String doTest(EntityLivingBase entity) {
        Entity vehicle = entity.getRidingEntity();
        if (vehicle == null || vehicle.isDead) {
            return EMPTY;
        }
        return doIdTest(vehicle);
    }

    private String doIdTest(Entity entity) {
        ResourceLocation key;
        if (!this.idTest.isEmpty() && (key = EntityList.getKey(entity)) != null && this.idTest.contains(key)) {
            return this.idPre + key;
        }
        return EMPTY;
    }
}
