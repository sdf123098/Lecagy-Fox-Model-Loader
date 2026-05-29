package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class StarModelsCapabilityProvider implements ICapabilitySerializable<NBTTagList> {

    @CapabilityInject(StarModelsCapability.class)
    public static Capability<StarModelsCapability> STAR_MODELS_CAP = null;

    private StarModelsCapability capability = null;

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == STAR_MODELS_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == STAR_MODELS_CAP) {
            return STAR_MODELS_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private StarModelsCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new StarModelsCapability();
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
