package com.elfmcys.yesstevemodel.capability;

import com.google.common.collect.Sets;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTBase;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Iterator;
import java.util.Optional;
import java.util.Set;

public class AuthModelsCapability {

    private Set<String> authModels = Sets.newHashSet();

    public static Optional<AuthModelsCapability> get(EntityPlayer player) {
        return com.elfmcys.yesstevemodel.capability.forge.AuthModelsCapabilityImpl.get(player);
    }

    public void addModel(String str) {
        this.authModels.add(str);
    }

    public void copyFrom(AuthModelsCapability other) {
        this.authModels = other.authModels;
    }

    public void removeModel(String str) {
        this.authModels.remove(str);
    }

    public boolean containsModel(String str) {
        return this.authModels.contains(str);
    }

    public Set<String> getAuthModels() {
        return this.authModels;
    }

    public void setAuthModels(Set<String> set) {
        this.authModels = set;
    }

    public void clear() {
        this.authModels.clear();
    }

    public NBTTagList serializeNBT() {
        NBTTagList listTag = new NBTTagList();
        for (String authModel : this.authModels) {
            listTag.appendTag(new NBTTagString(authModel));
        }
        return listTag;
    }

    public void deserializeNBT(NBTTagList listTag) {
        this.authModels.clear();
        for (NBTBase tag : listTag) {
            this.authModels.add(((NBTTagString) tag).getString());
        }
    }
}