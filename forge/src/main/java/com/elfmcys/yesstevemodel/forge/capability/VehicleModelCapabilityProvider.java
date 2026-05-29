package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.VehicleModelCapability;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class VehicleModelCapabilityProvider implements ICapabilitySerializable<NBTTagCompound> {

    @CapabilityInject(VehicleModelCapability.class)
    public static Capability<VehicleModelCapability> VEHICLE_MODEL_CAP = null;

    private VehicleModelCapability capability = null;

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == VEHICLE_MODEL_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == VEHICLE_MODEL_CAP) {
            return VEHICLE_MODEL_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private VehicleModelCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new VehicleModelCapability();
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
