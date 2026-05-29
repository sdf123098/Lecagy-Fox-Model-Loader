package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.forge.capability.StarModelsCapabilityProvider;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Optional;

public final class StarModelsCapabilityImpl {

    private StarModelsCapabilityImpl() {
    }

    public static Optional<StarModelsCapability> get(EntityPlayer player) {
        return Optional.ofNullable((StarModelsCapability) player.getCapability(StarModelsCapabilityProvider.STAR_MODELS_CAP, null));
    }
}
