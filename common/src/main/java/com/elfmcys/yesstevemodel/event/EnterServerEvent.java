package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.forge.capability.AuthModelsCapabilityProvider;
import com.elfmcys.yesstevemodel.forge.capability.ModelInfoCapabilityProvider;
import com.elfmcys.yesstevemodel.forge.capability.StarModelsCapabilityProvider;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CSetModelAndTexturePacket;
import com.elfmcys.yesstevemodel.network.message.S2CSyncAuthModelsPacket;
import com.elfmcys.yesstevemodel.network.message.S2CSyncStarModelsPacket;
import com.elfmcys.yesstevemodel.network.message.S2CVersionCheckPacket;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public final class EnterServerEvent {

    private EnterServerEvent() {
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;

        NetworkHandler.sendToClientPlayer(new S2CVersionCheckPacket(), player);

        ModelInfoCapability modelInfoCap = ModelInfoCapabilityProvider.MODEL_INFO_CAP != null
                ? player.getCapability(ModelInfoCapabilityProvider.MODEL_INFO_CAP, null) : null;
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

        // Sync authorized models
        if (AuthModelsCapabilityProvider.AUTH_MODELS_CAP != null) {
            AuthModelsCapability authCap = player.getCapability(AuthModelsCapabilityProvider.AUTH_MODELS_CAP, null);
            if (authCap != null) {
                NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(authCap.getAuthModels()), player);
            }
        }

        // Sync starred models
        if (StarModelsCapabilityProvider.STAR_MODELS_CAP != null) {
            StarModelsCapability starCap = player.getCapability(StarModelsCapabilityProvider.STAR_MODELS_CAP, null);
            if (starCap != null) {
                NetworkHandler.sendToClientPlayer(new S2CSyncStarModelsPacket(starCap.getStarModels()), player);
            }
        }
    }
}
