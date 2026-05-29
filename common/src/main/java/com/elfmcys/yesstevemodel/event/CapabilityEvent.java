package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileModelCapability;
import com.elfmcys.yesstevemodel.capability.VehicleModelCapability;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import com.elfmcys.yesstevemodel.forge.capability.*;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public final class CapabilityEvent {

    private CapabilityEvent() {
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        EntityPlayer oldPlayer = event.getOriginal();
        EntityPlayer newPlayer = event.getEntityPlayer();

        // Copy capabilities from old to new player
        ModelInfoCapability oldCap = getModelInfoCap(oldPlayer);
        ModelInfoCapability newCap = getModelInfoCap(newPlayer);
        if (oldCap != null && newCap != null) {
            newCap.copyFrom(oldCap);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        Entity entity = event.getWorld() != null ? event.getEntity() : null;
        if (!(entity instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) entity;

        ModelInfoCapability modelInfoCap = getModelInfoCap(player);
        if (modelInfoCap != null) {
            if (!NetworkHandler.isPlayerConnected(player) && !modelInfoCap.isMandatory()) {
                modelInfoCap.markDirty();
            } else {
                modelInfoCap.stopAnimation(player);
                S2CSetModelAndTexturePacket msg = modelInfoCap.createSyncMessage(player, false).orElse(null);
                if (msg != null) {
                    NetworkHandler.sendToClientPlayer(msg, player);
                } else {
                    modelInfoCap.markDirty();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!YesSteveModel.isAvailable()) {
            return;
        }

        net.minecraft.server.MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }

        List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
        boolean lowBandwidth = ServerConfig.LOW_BANDWIDTH_USAGE;

        for (EntityPlayerMP player : players) {
            ModelInfoCapability cap = getModelInfoCap(player);
            if (cap == null) continue;

            if (!NetworkHandler.isPlayerConnected(player) && !cap.isMandatory()) {
                int tick = player.ticksExisted;
                if (tick == 200 || tick == 600 || tick == 1800) {
                    NetworkHandler.sendToClientPlayer(new S2CVersionCheckPacket(), player);
                }
                continue;
            }

            if (cap.isDirty()) {
                cap.getAnimSync().updateAndSync(player, false, lowBandwidth);
                S2CSetModelAndTexturePacket msg = cap.createSyncMessage(player, true).orElse(null);
                if (msg != null) {
                    cap.clearDirty();
                    NetworkHandler.sendToTrackingEntityAndSelf(msg, player);
                }
            } else {
                cap.getAnimSync().updateAndSync(player, true, lowBandwidth);
            }
        }
    }

    public static void syncProjectileModel(Entity projectile, EntityPlayerMP serverPlayer) {
        ModelInfoCapability modelInfoCap = getModelInfoCap(serverPlayer);
        if (modelInfoCap == null) return;
        if (!NetworkHandler.isPlayerConnected(serverPlayer) && !modelInfoCap.isMandatory()) return;

        ProjectileModelCapability projCap = ProjectileModelCapabilityProvider.PROJECTILE_MODEL_CAP != null
                ? projectile.getCapability(ProjectileModelCapabilityProvider.PROJECTILE_MODEL_CAP, null) : null;
        if (projCap != null) {
            projCap.setModel(modelInfoCap.getModelId(), modelInfoCap.getMolangVars().orElse(null));
            NetworkHandler.sendToTrackingEntity(new S2CSyncProjectileModelPacket(projectile.getEntityId(), projCap), projectile);
        }
    }

    public static void syncVehicleModel(Entity entity, EntityPlayerMP serverPlayer) {
        ModelInfoCapability modelInfoCap = getModelInfoCap(serverPlayer);
        if (modelInfoCap == null) return;
        if (!NetworkHandler.isPlayerConnected(serverPlayer) && !modelInfoCap.isMandatory()) return;

        VehicleModelCapability vehCap = VehicleModelCapabilityProvider.VEHICLE_MODEL_CAP != null
                ? entity.getCapability(VehicleModelCapabilityProvider.VEHICLE_MODEL_CAP, null) : null;
        if (vehCap != null) {
            vehCap.setModel(modelInfoCap.getModelId(), modelInfoCap.getMolangVars().orElse(null));
            NetworkHandler.sendToTrackingEntity(new S2CSyncVehicleModelPacket(entity.getEntityId(), vehCap), entity);
        }
    }

    public static ModelInfoCapability getModelInfoCap(EntityPlayer player) {
        if (ModelInfoCapabilityProvider.MODEL_INFO_CAP == null) return null;
        return player.getCapability(ModelInfoCapabilityProvider.MODEL_INFO_CAP, null);
    }

    public static Object getAuthModelsCap(EntityPlayer player) {
        if (AuthModelsCapabilityProvider.AUTH_MODELS_CAP == null) return null;
        return player.getCapability(AuthModelsCapabilityProvider.AUTH_MODELS_CAP, null);
    }

    public static Object getStarModelsCap(EntityPlayer player) {
        if (StarModelsCapabilityProvider.STAR_MODELS_CAP == null) return null;
        return player.getCapability(StarModelsCapabilityProvider.STAR_MODELS_CAP, null);
    }
}
