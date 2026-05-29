package com.elfmcys.yesstevemodel.capability;

import com.google.common.collect.Sets;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTBase;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Iterator;
import java.util.Optional;
import java.util.Set;

public class StarModelsCapability {

    private Set<String> starModels = Sets.newHashSet();

    public static Optional<StarModelsCapability> get(EntityPlayer player) {
        return com.elfmcys.yesstevemodel.capability.forge.StarModelsCapabilityImpl.get(player);
    }

    public void addModel(String str) {
        this.starModels.add(str);
    }

    public void copyFrom(StarModelsCapability other) {
        this.starModels = other.starModels;
    }

    public void removeModel(String str) {
        this.starModels.remove(str);
    }

    public boolean containsModel(String str) {
        return this.starModels.contains(str);
    }

    public Set<String> getStarModels() {
        return this.starModels;
    }

    public void setStarModels(Set<String> set) {
        this.starModels = set;
    }

    public void clear() {
        this.starModels.clear();
    }

    public NBTTagList serializeNBT() {
        NBTTagList listTag = new NBTTagList();
        Iterator<String> it = this.starModels.iterator();
        while (it.hasNext()) {
            listTag.appendTag(new NBTTagString(it.next()));
        }
        return listTag;
    }

    public void deserializeNBT(NBTTagList listTag) {
        this.starModels.clear();
        Iterator it = listTag.iterator();
        while (it.hasNext()) {
            this.starModels.add(((NBTTagString) it.next()).getString());
        }
    }
}