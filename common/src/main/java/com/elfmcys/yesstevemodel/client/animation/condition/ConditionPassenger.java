package com.elfmcys.yesstevemodel.client.animation.condition;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;

import java.util.List;

public class ConditionPassenger {

    private static final String EMPTY = "";

    private final ObjectOpenHashSet<ResourceLocation> idTest = new ObjectOpenHashSet<>();

    private final String idPre;

    public ConditionPassenger() {
        this.idPre = "passenger$";
    }

    public void doTest(String name) {
        int preSize = this.idPre.length();
        if (name.length() <= preSize) {
            return;
        }
        String strSubstring = name.substring(preSize);
        if (name.startsWith(this.idPre)) {
            try {
                this.idTest.add(new ResourceLocation(strSubstring));
            } catch (Exception e) {
                // Invalid resource location
            }
        }
        // Tag tests not supported in 1.12.2 (no TagKey system)
    }

    public String doTest(EntityLivingBase entity) {
        List<Entity> passengers = entity.getPassengers();
        if (passengers.isEmpty()) {
            return EMPTY;
        }
        Entity firstPassenger = passengers.get(0);
        if (firstPassenger.isDead) {
            return EMPTY;
        }
        return doIdTest(firstPassenger);
    }

    private String doIdTest(Entity entity) {
        ResourceLocation key;
        if (!this.idTest.isEmpty() && (key = EntityList.getKey(entity)) != null && this.idTest.contains(key)) {
            return this.idPre + key;
        }
        return EMPTY;
    }
}
