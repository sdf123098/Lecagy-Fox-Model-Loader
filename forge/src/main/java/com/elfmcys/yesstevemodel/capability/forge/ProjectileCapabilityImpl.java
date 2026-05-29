package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.forge.capability.ProjectileCapabilityProvider;
import net.minecraft.entity.Entity;

import java.util.Optional;

public final class ProjectileCapabilityImpl {

    private ProjectileCapabilityImpl() {
    }

    public static Optional<ProjectileCapability> get(Entity entity) {
        return Optional.ofNullable((ProjectileCapability) entity.getCapability(ProjectileCapabilityProvider.PROJECTILE_CAP, null));
    }
}
