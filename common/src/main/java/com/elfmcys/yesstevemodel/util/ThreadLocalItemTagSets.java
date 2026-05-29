package com.elfmcys.yesstevemodel.util;

import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import net.minecraft.item.Item;

public class ThreadLocalItemTagSets {

    public static final ThreadLocal<ReferenceOpenHashSet<Item>> ITEM_SET = ThreadLocal.withInitial(() -> new ReferenceOpenHashSet<>(16));

    // TODO: 1.12.2 doesn't have TagKey - commented out
    // public static final ThreadLocal<ReferenceArrayList<TagKey<Item>>> TAG_KEY_LIST = ThreadLocal.withInitial(() -> new ReferenceArrayList<>(16));
}