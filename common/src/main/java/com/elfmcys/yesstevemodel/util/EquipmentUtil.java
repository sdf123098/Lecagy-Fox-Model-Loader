package com.elfmcys.yesstevemodel.util;

import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import org.apache.commons.lang3.EnumUtils;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class EquipmentUtil {

    private static final Object2ReferenceOpenHashMap<String, EntityEquipmentSlot> SLOT_BY_NAME = new Object2ReferenceOpenHashMap<>((Map) Arrays.stream(EntityEquipmentSlot.values()).collect(Collectors.toMap(equipmentSlot -> equipmentSlot.getName().toLowerCase(Locale.US), equipmentSlot2 -> equipmentSlot2)));

    public static Optional<EnumAction> getEnumActionByName(String str) {
        return Optional.ofNullable(EnumUtils.getEnum(EnumAction.class, str.toUpperCase(Locale.US)));
    }

    public static Optional<EntityEquipmentSlot> getEntityEquipmentSlotByName(String str) {
        return Optional.ofNullable(SLOT_BY_NAME.get(str));
    }
}