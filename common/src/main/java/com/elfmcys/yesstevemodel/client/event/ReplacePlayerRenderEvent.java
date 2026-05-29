package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;

public class ReplacePlayerRenderEvent {

    private ReplacePlayerRenderEvent() {
    }

    /**
     * Called before player rendering. Returns true if the default render should be cancelled.
     */
    public static boolean onRenderPlayerPre(EntityPlayer entity, float partialTick, int packedLight) {
        return onRenderPlayerPre(entity, partialTick, packedLight, 0.0d, 0.0d, 0.0d);
    }

    public static boolean onRenderPlayerPre(EntityPlayer entity, float partialTick, int packedLight, double x, double y, double z) {
        if (!YesSteveModel.isAvailable()) {
            return false;
        }
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (entity.equals(localPlayer) && GeneralConfig.DISABLE_SELF_MODEL) {
            return false;
        }
        if ((!entity.equals(localPlayer) && GeneralConfig.DISABLE_OTHER_MODEL) || entity.isSpectator()) {
            return false;
        }
        boolean[] cancelled = {false};
        PlayerCapability.get(entity).ifPresent(cap -> {
            if (cap.isModelActive()) {
                cap.tickModel();
                if (!cap.isModelReady()) {
                    return;
                }
                // TODO: FirstPerson/PlayerAnimator/RealCamera compat for 1.12.2
                cancelled[0] = true;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x, y, z);
                RendererManager.getPlayerRenderer().render(entity, entity.rotationYaw, partialTick, packedLight);
                GlStateManager.popMatrix();
            }
        });
        return cancelled[0];
    }
}
