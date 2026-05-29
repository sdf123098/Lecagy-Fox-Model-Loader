package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class AuthModelsCapabilityProvider implements ICapabilitySerializable<NBTTagList> {

    @CapabilityInject(AuthModelsCapability.class)
    public static Capability<AuthModelsCapability> AUTH_MODELS_CAP = null;

    private AuthModelsCapability capability = null;

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == AUTH_MODELS_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == AUTH_MODELS_CAP) {
            return AUTH_MODELS_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private AuthModelsCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new AuthModelsCapability();
        }
        return this.capability;
    }

    @Override
    public NBTTagList serializeNBT() {
        return getOrCreateCapability().serializeNBT();
    }

    @Override
    public void deserializeNBT(NBTTagList nbt) {
        getOrCreateCapability().deserializeNBT(nbt);
    }
}
