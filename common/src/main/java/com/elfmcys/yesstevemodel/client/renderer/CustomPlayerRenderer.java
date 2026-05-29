package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.client.renderer.layer.CustomPlayerArmorLayer;
import com.elfmcys.yesstevemodel.client.renderer.layer.CustomPlayerElytraLayer;
import com.elfmcys.yesstevemodel.client.renderer.layer.CustomPlayerItemInHandLayer;
import com.elfmcys.yesstevemodel.client.renderer.layer.CustomPlayerParrotLayer;
import com.elfmcys.yesstevemodel.event.api.SpecialPlayerRenderEvent;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoReplacedEntityRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class CustomPlayerRenderer extends GeoReplacedEntityRenderer<EntityPlayer, CustomPlayerEntity> {

    private ResourceLocation currentTexture;

    public CustomPlayerRenderer(RenderManager renderManager) {
        super(renderManager);
        addLayerRenderer(new CustomPlayerItemInHandLayer());
        addLayerRenderer(new CustomPlayerElytraLayer(renderManager));
        addLayerRenderer(new CustomPlayerParrotLayer());
        addLayerRenderer(new CustomPlayerArmorLayer(renderManager));
    }

    /**
     * Renders the player with the YSM model. Called from ReplacePlayerRenderEvent.
     */
    public void render(EntityPlayer player, float entityYaw, float partialTick, int packedLight) {
        PlayerCapability capability;
        if ((capability = PlayerCapability.get(player).orElse(null)) == null) {
            return;
        }
        capability.tickModel();
        SpecialPlayerRenderEvent renderEvent = new SpecialPlayerRenderEvent(player, capability, capability.getModelId());
        this.currentTexture = renderEvent.getTextureLocation();
        if (!SpecialPlayerRenderEvent.post(renderEvent)) {
            return;
        }
        renderEntityWithTexture(capability, renderEvent.getTextureLocation(), entityYaw, partialTick, packedLight);
    }

    @Override
    protected boolean canRenderName(EntityLivingBase entity) {
        Minecraft minecraft;
        EntityPlayerSP localPlayer;
        double dDistanceSq = entity.getDistanceSq(this.renderManager.viewerPosX, this.renderManager.viewerPosY, this.renderManager.viewerPosZ);
        float nameRenderDistance = entity.isSneaking() ? 32.0f : 64.0f;
        if (dDistanceSq >= nameRenderDistance * nameRenderDistance || (localPlayer = (minecraft = Minecraft.getMinecraft()).player) == null) {
            return false;
        }
        boolean isVisible = !(entity.isInvisibleToPlayer(localPlayer));
        if (entity != localPlayer) {
            Team team = entity.getTeam();
            Team team2 = localPlayer.getTeam();
            if (team != null) {
                switch (team.getNameTagVisibility()) {
                    case ALWAYS:
                        return isVisible;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return team2 == null ? isVisible : team.isSameTeam(team2) && (team.getAllowFriendlyFire() || isVisible);
                    case HIDE_FOR_OWN_TEAM:
                        return team2 == null ? isVisible : !team.isSameTeam(team2) && isVisible;
                    default:
                        return false;
                }
            }
        }
        return Minecraft.isGuiEnabled() && entity != minecraft.getRenderViewEntity() && isVisible && !entity.isRiding();
    }

    @NotNull
    public ResourceLocation getEntityTexture(net.minecraft.entity.Entity entity) {
        if (entity instanceof EntityPlayer) {
            return this.currentTexture == null ? PlayerCapability.get((EntityPlayer) entity).map(PlayerCapability::getTextureLocation).orElse(new ResourceLocation("missingno")) : this.currentTexture;
        }
        return new ResourceLocation("missingno");
    }

    @Override
    public void setupRotations(EntityPlayer player, float entityYaw, float partialTicks) {
        super.setupRotations(player, entityYaw, partialTicks);
        Entity vehicle = player.getRidingEntity();
        // TODO: vehicle-specific rotation offsets for mod compat
    }
}
