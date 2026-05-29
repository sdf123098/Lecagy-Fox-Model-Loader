package com.elfmcys.yesstevemodel.forge;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.capability.VehicleModelCapability;
import com.elfmcys.yesstevemodel.forge.capability.*;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CSetModelAndTexturePacket;
import com.elfmcys.yesstevemodel.network.message.S2CSyncProjectileModelPacket;
import com.elfmcys.yesstevemodel.network.message.S2CSyncVehicleModelPacket;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.FMLCommonHandler;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public final class ForgeCapabilityHooks {

    private static final ResourceLocation MODEL_INFO_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "model_id");
    private static final ResourceLocation PROJECTILE_MODEL_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "projectile_model_id");
    private static final ResourceLocation VEHICLE_MODEL_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "vehicle_model_id");
    private static final ResourceLocation AUTH_MODELS_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "own_models");
    private static final ResourceLocation STAR_MODELS_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "star_models");
    private static final ResourceLocation PLAYER_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "animatable");
    private static final ResourceLocation PROJECTILE_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "projectile_animatable");
    private static final ResourceLocation VEHICLE_CAP_RL = new ResourceLocation(YesSteveModel.MOD_ID, "vehicle_animatable");

    private ForgeCapabilityHooks() {
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        boolean isServer = FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER;

        if (entity instanceof EntityPlayer) {
            if (isServer && !event.getCapabilities().containsKey(MODEL_INFO_CAP_RL)) {
                event.addCapability(MODEL_INFO_CAP_RL, new ModelInfoCapabilityProvider());
            }
            if (!event.getCapabilities().containsKey(AUTH_MODELS_CAP_RL)) {
                event.addCapability(AUTH_MODELS_CAP_RL, new AuthModelsCapabilityProvider());
            }
            if (!event.getCapabilities().containsKey(STAR_MODELS_CAP_RL)) {
                event.addCapability(STAR_MODELS_CAP_RL, new StarModelsCapabilityProvider());
            }
        } else if (isProjectile(entity)) {
            if (isServer && !event.getCapabilities().containsKey(PROJECTILE_MODEL_CAP_RL)) {
                event.addCapability(PROJECTILE_MODEL_CAP_RL, new ProjectileModelCapabilityProvider());
            }
        } else if (isServer && !event.getCapabilities().containsKey(VEHICLE_MODEL_CAP_RL)) {
            event.addCapability(VEHICLE_MODEL_CAP_RL, new VehicleModelCapabilityProvider());
        }

        if (!isServer && entity.world.isRemote) {
            if (entity instanceof AbstractClientPlayer) {
                if (!event.getCapabilities().containsKey(PLAYER_CAP_RL)) {
                    event.addCapability(PLAYER_CAP_RL, new PlayerCapabilityProvider((AbstractClientPlayer) entity));
                }
            }
            if (!event.getCapabilities().containsKey(VEHICLE_CAP_RL)) {
                event.addCapability(VEHICLE_CAP_RL, new VehicleCapabilityProvider(entity));
                if (isProjectile(entity) && !event.getCapabilities().containsKey(PROJECTILE_CAP_RL)) {
                    event.addCapability(PROJECTILE_CAP_RL, new ProjectileCapabilityProvider(entity));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking startTracking) {
        Entity target = startTracking.getTarget();
        EntityPlayer tracker = startTracking.getEntityPlayer();

        if (target instanceof EntityPlayerMP) {
            EntityPlayerMP trackPlayer = (EntityPlayerMP) target;
            ModelInfoCapability cap = ModelInfoCapabilityProvider.MODEL_INFO_CAP != null
                    ? trackPlayer.getCapability(ModelInfoCapabilityProvider.MODEL_INFO_CAP, null)
                    : null;
            if (cap != null) {
                if (!NetworkHandler.isPlayerConnected(trackPlayer) && !cap.isMandatory()) {
                    return;
                }
                S2CSetModelAndTexturePacket msg = cap.createSyncMessage(trackPlayer, false).orElse(null);
                if (msg != null) {
                    NetworkHandler.sendToClientPlayer(msg, tracker);
                } else {
                    cap.markDirty();
                }
            }
            return;
        }

        if (isProjectile(target)) {
            ProjectileModelCapability projCap = ProjectileModelCapabilityProvider.PROJECTILE_MODEL_CAP != null
                    ? target.getCapability(ProjectileModelCapabilityProvider.PROJECTILE_MODEL_CAP, null)
                    : null;
            if (projCap != null && projCap.isInitialized()) {
                NetworkHandler.sendToClientPlayer(
                        new S2CSyncProjectileModelPacket(target.getEntityId(), projCap), tracker);
            }
        } else {
            VehicleModelCapability vehCap = VehicleModelCapabilityProvider.VEHICLE_MODEL_CAP != null
                    ? target.getCapability(VehicleModelCapabilityProvider.VEHICLE_MODEL_CAP, null)
                    : null;
            if (vehCap != null && vehCap.isInitialized()) {
                NetworkHandler.sendToClientPlayer(
                        new S2CSyncVehicleModelPacket(target.getEntityId(), vehCap), tracker);
            }
        }
    }

    private static boolean isProjectile(Entity entity) {
        return entity instanceof EntityThrowable || entity instanceof EntityArrow;
    }
}
