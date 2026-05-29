package com.elfmcys.yesstevemodel.client.animation.condition;

import com.elfmcys.yesstevemodel.util.EquipmentUtil;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;

import net.minecraft.util.ResourceLocation;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConditionArmor {

    private static final Pattern ID_PRE_REG = Pattern.compile("^(.+?)\\$(.*?)$");
    private static final String EMPTY = "";

    private final Reference2ReferenceOpenHashMap<EntityEquipmentSlot, ObjectOpenHashSet<ResourceLocation>> idTest = new Reference2ReferenceOpenHashMap<>();

    public void addTest(String str) {
        Matcher matcher = ID_PRE_REG.matcher(str);
        if (matcher.find()) {
            EntityEquipmentSlot slot = getType(matcher.group(1));
            if (slot == null) {
                return;
            }
            String strGroup = matcher.group(2);
            try {
                this.idTest.computeIfAbsent(slot, obj -> new ObjectOpenHashSet<>()).add(new ResourceLocation(strGroup));
            } catch (Exception e) {
                return;
            }
        }
        // Tag tests not supported in 1.12.2 (no TagKey system)
    }

    public String doTest(EntityLivingBase entity, EntityEquipmentSlot slot) {
        if (entity.getItemStackFromSlot(slot).isEmpty()) {
            return EMPTY;
        }
        return doIdTest(entity, slot);
    }

    private String doIdTest(EntityLivingBase livingEntity, EntityEquipmentSlot equipmentSlot) {
        if (this.idTest.isEmpty() || !this.idTest.containsKey(equipmentSlot) || this.idTest.get(equipmentSlot).isEmpty()) {
            return EMPTY;
        }
        Set<ResourceLocation> set = this.idTest.get(equipmentSlot);
        ResourceLocation key = Item.REGISTRY.getNameForObject(livingEntity.getItemStackFromSlot(equipmentSlot).getItem());
        if (key != null && set.contains(key)) {
            return equipmentSlot.getName() + "$" + key;
        }
        return EMPTY;
    }

    public boolean hasFilter(EntityEquipmentSlot equipmentSlot) {
        return this.idTest.containsKey(equipmentSlot);
    }

    @Nullable
    public static EntityEquipmentSlot getType(String type) {
        return EquipmentUtil.getEntityEquipmentSlotByName(type).orElse(null);
    }
}
