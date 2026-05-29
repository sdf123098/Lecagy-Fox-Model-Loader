package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ModelInfoCapabilityProvider implements ICapabilitySerializable<NBTTagCompound> {

    @CapabilityInject(ModelInfoCapability.class)
    public static Capability<ModelInfoCapability> MODEL_INFO_CAP = null;

    private ModelInfoCapability capability = null;

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == MODEL_INFO_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == MODEL_INFO_CAP) {
            return MODEL_INFO_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private ModelInfoCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new ModelInfoCapability();
        }
        return this.capability;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        return getOrCreateCapability().serializeNBT();
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        getOrCreateCapability().deserializeNBT(nbt);
    }
}
