package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.EnumHandSide;
import net.minecraft.entity.player.EntityPlayer;

public class ReplacePlayerHandRenderEvent {

    private ReplacePlayerHandRenderEvent() {
    }

    /**
     * Called before arm rendering. Returns true if the default render should be cancelled.
     */
    public static boolean onRenderArm(EntityPlayer player, EnumHandSide arm, int packedLight) {
        if (!YesSteveModel.isAvailable() || GeneralConfig.DISABLE_SELF_MODEL || GeneralConfig.DISABLE_SELF_HANDS) {
            return false;
        }
        if (!(player instanceof EntityPlayerSP)) {
            return false;
        }
        EntityPlayerSP localPlayer = (EntityPlayerSP) player;
        boolean[] cancelled = {false};
        PlayerCapability.get(localPlayer).ifPresent(cap -> {
            if (!cap.isModelActive()) {
                return;
            }
            cap.tickModel();
            if (!cap.isModelReady()) {
                return;
            }
            ModelAssembly context = cap.getModelAssembly();
            if (context == null || !hasArmBone(arm, context.getAnimationBundle().getArmModel())) {
                return;
            }
            RendererManager.getHandRenderer().renderHandItem(localPlayer, context, cap, arm, packedLight, Minecraft.getMinecraft().getRenderPartialTicks());
            cancelled[0] = true;
        });
        return cancelled[0];
    }

    private static boolean hasArmBone(EnumHandSide handSide, GeoModel meshData) {
        if (handSide == EnumHandSide.LEFT) {
            return meshData.hasCustomLeftHand;
        }
        return meshData.hasCustomRightHand;
    }
}
