package com.elfmcys.yesstevemodel.capability.forge;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.forge.capability.PlayerCapabilityProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Optional;

public final class PlayerCapabilityImpl {

    private PlayerCapabilityImpl() {
    }

    public static Optional<PlayerCapability> get(EntityPlayer player) {
        if (PlayerCapabilityProvider.PLAYER_CAP == null) {
            return Optional.empty();
        }
        PlayerCapability cap = player.getCapability(PlayerCapabilityProvider.PLAYER_CAP, null);
        return Optional.ofNullable(cap);
    }

    public static Optional<PlayerCapability> get(Entity entity) {
        if (PlayerCapabilityProvider.PLAYER_CAP == null) {
            return Optional.empty();
        }
        PlayerCapability cap = entity.getCapability(PlayerCapabilityProvider.PLAYER_CAP, null);
        return Optional.ofNullable(cap);
    }
}
