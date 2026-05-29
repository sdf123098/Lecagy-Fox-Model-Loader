package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ProjectileModelCapabilityProvider implements ICapabilitySerializable<NBTTagCompound> {

    @CapabilityInject(ProjectileModelCapability.class)
    public static Capability<ProjectileModelCapability> PROJECTILE_MODEL_CAP = null;

    private ProjectileModelCapability capability = null;

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == PROJECTILE_MODEL_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == PROJECTILE_MODEL_CAP) {
            return PROJECTILE_MODEL_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private ProjectileModelCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new ProjectileModelCapability();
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
