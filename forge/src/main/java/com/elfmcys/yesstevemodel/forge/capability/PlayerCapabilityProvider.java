package com.elfmcys.yesstevemodel.forge.capability;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PlayerCapabilityProvider implements ICapabilityProvider {

    @CapabilityInject(PlayerCapability.class)
    public static Capability<PlayerCapability> PLAYER_CAP = null;

    private PlayerCapability capability;

    private AbstractClientPlayer player;

    public PlayerCapabilityProvider(AbstractClientPlayer abstractClientPlayer) {
        this.player = abstractClientPlayer;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == PLAYER_CAP;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == PLAYER_CAP) {
            return PLAYER_CAP.cast(getOrCreateCapability());
        }
        return null;
    }

    private PlayerCapability getOrCreateCapability() {
        if (this.capability == null) {
            this.capability = new PlayerCapability(this.player);
            this.player = null;
        }
        return this.capability;
    }
}
