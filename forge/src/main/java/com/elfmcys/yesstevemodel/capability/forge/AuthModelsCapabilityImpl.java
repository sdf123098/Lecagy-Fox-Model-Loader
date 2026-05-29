package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.forge.capability.AuthModelsCapabilityProvider;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Optional;

public final class AuthModelsCapabilityImpl {

    private AuthModelsCapabilityImpl() {
    }

    public static Optional<AuthModelsCapability> get(EntityPlayer player) {
        return Optional.ofNullable((AuthModelsCapability) player.getCapability(AuthModelsCapabilityProvider.AUTH_MODELS_CAP, null));
    }
}
