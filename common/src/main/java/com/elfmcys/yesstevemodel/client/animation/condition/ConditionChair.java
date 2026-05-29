package com.elfmcys.yesstevemodel.client.animation.condition;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;

public class ConditionChair {

    private static final String EMPTY = "";

    private final ObjectOpenHashSet<String> idTest = new ObjectOpenHashSet<>();

    private final String idPre;

    public ConditionChair() {
        this.idPre = "chair$";
    }

    public void addTest(String name) {
        int preSize = this.idPre.length();
        if (name.length() <= preSize) {
            return;
        }
        String strSubstring = name.substring(preSize);
        if (name.startsWith(this.idPre)) {
            try {
                new ResourceLocation(strSubstring);
                this.idTest.add(strSubstring);
            } catch (Exception e) {
                /* Invalid resource location */
            }
        }
    }

    public String doTest(Entity entity) {
        // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
//        Entity vehicle = entity.getVehicle();
//        if (TouhouLittleMaidCompat.isSimplePlanesEntity(vehicle)) {
//            return doIdTest(vehicle);
//        }
        return EMPTY;
    }

    private String doIdTest(Entity entity) {
        if (this.idTest.isEmpty()) {
            return EMPTY;
        }
        // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
//        String modelId = TouhouLittleMaidCompat.getMaidEntityId(entity);
//        if (this.idTest.contains(modelId)) {
//            return this.idPre + modelId;
//        }
        return EMPTY;
    }
}