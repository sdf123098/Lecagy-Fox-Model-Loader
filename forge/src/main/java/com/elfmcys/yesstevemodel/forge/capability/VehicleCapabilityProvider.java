package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class VehicleCapabilityProvider implements ICapabilityProvider {

    @CapabilityInject(VehicleCapability.class)
    public static Capability<VehicleCapability> VEHICLE_CAP = null;

    private VehicleCapability capability;

    private Entity entity;

    public VehicleCapabilityProvider(Entity entity) {
        this.entity = entity;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == VEHICLE_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == VEHICLE_CAP) {
            return VEHICLE_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private VehicleCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new VehicleCapability(this.entity);
            this.entity = null;
        }
        return this.capability;
    }
}
