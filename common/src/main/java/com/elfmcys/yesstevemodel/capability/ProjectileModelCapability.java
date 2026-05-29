package com.elfmcys.yesstevemodel.capability;

import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;

import java.util.Optional;

public class ProjectileModelCapability {

    public static Optional<ProjectileModelCapability> get(Entity entity) {
        return com.elfmcys.yesstevemodel.capability.forge.ProjectileModelCapabilityImpl.get(entity);
    }

    private String ownerModelId = "default";

    private boolean initialized = false;

    private Object2FloatOpenHashMap<String> molangVars = new Object2FloatOpenHashMap<>();

    public void setModel(String str, Object2FloatOpenHashMap<String> object2FloatOpenHashMap) {
        this.ownerModelId = str;
        this.initialized = true;
        this.molangVars = object2FloatOpenHashMap;
    }

    public void copyFrom(ProjectileModelCapability other) {
        this.ownerModelId = other.ownerModelId;
        this.initialized = other.initialized;
        this.molangVars = other.molangVars;
    }

    public String getOwnerModelId() {
        return this.ownerModelId;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public Object2FloatOpenHashMap<String> getMolangVars() {
        return this.molangVars;
    }

    public NBTTagCompound serializeNBT() {
        NBTTagCompound compoundTag = new NBTTagCompound();
        compoundTag.setString("owner_model_id", this.ownerModelId);
        compoundTag.setBoolean("initialized", this.initialized);
        NBTTagCompound compoundTag2 = new NBTTagCompound();
        this.molangVars.object2FloatEntrySet().forEach(entry -> {
            compoundTag2.setFloat(entry.getKey(), entry.getFloatValue());
        });
        compoundTag.setTag("molang_vars_server_bound", compoundTag2);
        return compoundTag;
    }

    public void deserializeNBT(NBTTagCompound compoundTag) {
        this.ownerModelId = compoundTag.getString("owner_model_id");
        this.initialized = compoundTag.getBoolean("initialized");
        this.molangVars.clear();
        NBTTagCompound compound = compoundTag.getCompoundTag("molang_vars_server_bound");
        for (String str : compound.getKeySet()) {
            this.molangVars.put(str, compound.getFloat(str));
        }
    }
}