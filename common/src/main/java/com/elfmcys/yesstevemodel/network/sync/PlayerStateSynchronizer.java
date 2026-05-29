package com.elfmcys.yesstevemodel.network.sync;

import com.elfmcys.yesstevemodel.client.event.ShieldBlockCooldownEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CSyncPlayerStatePacket;
import com.elfmcys.yesstevemodel.util.TickCounter;
import it.unimi.dsi.fastutil.objects.Object2ByteArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ByteMap;
import it.unimi.dsi.fastutil.objects.Object2ByteMaps;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;

public class PlayerStateSynchronizer {

    private TickCounter tickCounter;

    private boolean dirty;

    private boolean isFlying;

    private int experienceLevel = -1;

    private int health = -1;

    private int maxHealth = -1;

    private int foodLevel = -1;

    private float strafeInput = 0.0f;

    private float verticalInput = 0.0f;

    private float forwardInput = 0.0f;

    private boolean isShieldBlocking = false;

    private String syncedModelId = StringPool.EMPTY;

    private S2CSyncPlayerStatePacket syncMessage = new S2CSyncPlayerStatePacket(-1);

    public PlayerStateSynchronizer() {
        setDirty(false);
    }

    public void setDirty(boolean isDirty) {
        if (isDirty != this.dirty || this.tickCounter == null) {
            this.dirty = isDirty;
            if (this.dirty) {
                this.tickCounter = new TickCounter(3, 3.0f);
            } else {
                this.tickCounter = new TickCounter(4, 7.0f);
            }
        }
    }

    private S2CSyncPlayerStatePacket getOrCreateSyncMessage(EntityPlayerMP serverPlayer, boolean sendNow) {
        if (!sendNow || this.syncMessage.entityId != serverPlayer.getEntityId()) {
            this.syncMessage.reset(serverPlayer.getEntityId());
        }
        return this.syncMessage;
    }

    private void trySendSync(EntityPlayerMP serverPlayer) {
        if (!this.syncMessage.isEmpty() && this.tickCounter.tryIncrement()) {
            NetworkHandler.sendToTrackingEntityAndSelf(this.syncMessage, serverPlayer);
            this.syncMessage = new S2CSyncPlayerStatePacket(serverPlayer.getEntityId());
        }
    }

    public void updateAndSync(EntityPlayerMP serverPlayer, boolean sendNow, boolean isDirty) {
        setDirty(isDirty);
        S2CSyncPlayerStatePacket message = getOrCreateSyncMessage(serverPlayer, sendNow);
        if (this.experienceLevel != serverPlayer.experienceLevel) {
            this.experienceLevel = serverPlayer.experienceLevel;
            if (sendNow) {
                message.setExperienceLevel(this.experienceLevel);
            }
        }
        if (this.isFlying != serverPlayer.capabilities.isFlying) {
            this.isFlying = serverPlayer.capabilities.isFlying;
            if (sendNow) {
                message.setFlying(this.isFlying);
            }
        }
        if (this.health != ((int) serverPlayer.getHealth())) {
            this.health = (int) serverPlayer.getHealth();
            if (sendNow) {
                message.setHealth(this.health);
            }
        }
        if (this.maxHealth != ((int) serverPlayer.getMaxHealth())) {
            this.maxHealth = (int) serverPlayer.getMaxHealth();
            if (sendNow) {
                message.setMaxHealth(this.maxHealth);
            }
        }
        if (this.foodLevel != serverPlayer.getFoodStats().getFoodLevel()) {
            this.foodLevel = serverPlayer.getFoodStats().getFoodLevel();
            if (sendNow) {
                message.setFoodLevel(this.foodLevel);
            }
        }
        if (this.strafeInput != serverPlayer.moveStrafing) {
            this.strafeInput = serverPlayer.moveStrafing;
            if (sendNow) {
                message.setStrafeInput(this.strafeInput);
            }
        }
        if (this.verticalInput != serverPlayer.moveVertical) {
            this.verticalInput = serverPlayer.moveVertical;
            if (sendNow) {
                message.setVerticalInput(this.verticalInput);
            }
        }
        if (this.forwardInput != serverPlayer.moveForward) {
            this.forwardInput = serverPlayer.moveForward;
            if (sendNow) {
                message.setForwardInput(this.forwardInput);
            }
        }
        boolean onCooldown = ShieldBlockCooldownEvent.isOnCooldown(serverPlayer);
        if (this.isShieldBlocking != onCooldown) {
            this.isShieldBlocking = onCooldown;
            if (sendNow) {
                message.setShieldBlockCooldown(this.isShieldBlocking);
            }
        }
        if (sendNow) {
            trySendSync(serverPlayer);
        }
    }

    public void syncEffectAdded(EntityPlayerMP serverPlayer, Potion effect, int amplifier) {
        getOrCreateSyncMessage(serverPlayer, true).addEffect(effect, amplifier);
    }

    public void syncEffectRemoved(EntityPlayerMP serverPlayer, Potion effect) {
        getOrCreateSyncMessage(serverPlayer, true).removeEffect(effect);
    }

    public void syncModelSwitch(EntityPlayerMP serverPlayer, boolean sendNow, String modelId) {
        if (!StringUtils.isEmpty(modelId) || !StringUtils.isEmpty(this.syncedModelId)) {
            this.syncedModelId = modelId;
            getOrCreateSyncMessage(serverPlayer, sendNow).setModelSwitch(modelId);
            if (sendNow) {
                trySendSync(serverPlayer);
            }
        }
    }

    public void syncMolangVars(EntityPlayerMP serverPlayer, boolean sendNow, int hashId, Object2FloatMap<String> variables) {
        if (!this.dirty && sendNow) {
            getOrCreateSyncMessage(serverPlayer, true).setMolangVars(hashId, variables);
            trySendSync(serverPlayer);
        }
    }

    public S2CSyncPlayerStatePacket buildFullSyncMessage(EntityPlayerMP serverPlayer, boolean resetMessage) {
        if (resetMessage) {
            this.syncMessage.reset(serverPlayer.getEntityId());
        }
        S2CSyncPlayerStatePacket message = new S2CSyncPlayerStatePacket(serverPlayer.getEntityId());
        message.markFullSync();
        message.setFlying(serverPlayer.capabilities.isFlying);
        message.setExperienceLevel(serverPlayer.experienceLevel);
        message.setFoodLevel(serverPlayer.getFoodStats().getFoodLevel());
        Collection<PotionEffect> activeEffects = serverPlayer.getActivePotionEffects();
        if (activeEffects.isEmpty()) {
            message.setEffects(Object2ByteMaps.emptyMap());
        } else if (activeEffects.size() == 1) {
            PotionEffect instance = activeEffects.iterator().next();
            message.setEffects(Object2ByteMaps.singleton(instance.getPotion(), (byte) (instance.getAmplifier() + 1)));
        } else {
            Potion[] effectIds = new Potion[activeEffects.size()];
            byte[] amplifiers = new byte[activeEffects.size()];
            int i = 0;
            for (PotionEffect instance : activeEffects) {
                effectIds[i] = instance.getPotion();
                amplifiers[i] = (byte) (instance.getAmplifier() + 1);
                i++;
            }
            message.setEffects((Object2ByteMap<Potion>) new Object2ByteArrayMap(effectIds, amplifiers));
        }
        message.setHealth((int) serverPlayer.getHealth());
        message.setMaxHealth((int) serverPlayer.getMaxHealth());
        message.setStrafeInput(serverPlayer.moveStrafing);
        message.setVerticalInput(serverPlayer.moveVertical);
        message.setForwardInput(serverPlayer.moveForward);
        if (ShieldBlockCooldownEvent.isOnCooldown(serverPlayer)) {
            message.setShieldBlockCooldown(true);
        }
        message.setModelSwitch(this.syncedModelId);
        return message;
    }
}
