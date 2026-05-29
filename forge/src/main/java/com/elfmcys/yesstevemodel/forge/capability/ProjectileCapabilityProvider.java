package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ProjectileCapabilityProvider implements ICapabilityProvider {

    @CapabilityInject(ProjectileCapability.class)
    public static Capability<ProjectileCapability> PROJECTILE_CAP = null;

    private ProjectileCapability capability;

    private Entity projectile;

    public ProjectileCapabilityProvider(Entity projectile) {
        this.projectile = projectile;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == PROJECTILE_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == PROJECTILE_CAP) {
            return PROJECTILE_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private ProjectileCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new ProjectileCapability(this.projectile);
            this.projectile = null;
        }
        return this.capability;
    }
}
