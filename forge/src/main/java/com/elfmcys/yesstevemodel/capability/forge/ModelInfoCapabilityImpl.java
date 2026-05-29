package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.forge.capability.ModelInfoCapabilityProvider;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Optional;

public final class ModelInfoCapabilityImpl {

    private ModelInfoCapabilityImpl() {
    }

    public static Optional<ModelInfoCapability> get(EntityPlayer player) {
        return Optional.ofNullable((ModelInfoCapability) player.getCapability(ModelInfoCapabilityProvider.MODEL_INFO_CAP, null));
    }
}
