package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.forge.capability.ProjectileModelCapabilityProvider;
import net.minecraft.entity.Entity;

import java.util.Optional;

public final class ProjectileModelCapabilityImpl {

    private ProjectileModelCapabilityImpl() {
    }

    public static Optional<ProjectileModelCapability> get(Entity entity) {
        return Optional.ofNullable((ProjectileModelCapability) entity.getCapability(ProjectileModelCapabilityProvider.PROJECTILE_MODEL_CAP, null));
    }
}
