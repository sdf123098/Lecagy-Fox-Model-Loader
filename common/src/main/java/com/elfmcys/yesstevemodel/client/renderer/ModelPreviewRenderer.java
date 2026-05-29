package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.AnimationTracker;
import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.processor.IBone;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoReplacedEntityRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.util.AnimatableCacheUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.List;
import java.util.concurrent.ExecutionException;

public final class ModelPreviewRenderer {

    private static boolean isPreviewMode = false;
    private static boolean isExtraPlayerMode = false;
    private static boolean isFirstPersonMode = false;

    public static void setPreviewMode(boolean previewMode) {
        isPreviewMode = previewMode;
    }

    public static boolean isPreview() {
        return isPreviewMode;
    }

    public static void setExtraPlayerMode(boolean extraPlayerMode) {
        isExtraPlayerMode = extraPlayerMode;
    }

    public static boolean isExtraPlayer() {
        return isExtraPlayerMode;
    }

    public static void setFirstPersonMode(boolean firstPersonMode) {
        isFirstPersonMode = firstPersonMode;
    }

    public static boolean isFirstPerson() {
        // TODO: Compat removed - no 1.12.2 version (OculusCompat, FirstPersonCompat)
        return isFirstPersonMode;
    }

    public static void renderVehicleModel(Entity entity, float partialTick) {
        Entity vehicle = entity.getRidingEntity();
        if (vehicle != null) {
            VehicleCapability.get(vehicle).ifPresent(cap -> {
                int index;
                AnimatedGeoModel model;
                List<IBone> list;
                if (!cap.isModelInitialized() || !cap.isModelReady() || (index = vehicle.getPassengers().indexOf(entity)) < 0 || (model = cap.getCurrentModel()) == null || model.passengerGroupChains().isEmpty() || index >= model.passengerGroupChains().size() || (list = model.passengerGroupChains().get(index)) == null) {
                    return;
                }
                float lerpedYaw = vehicle.prevRotationYaw + (vehicle.rotationYaw - vehicle.prevRotationYaw) * partialTick;
                float bodyRotation = CustomVehicleRenderer.getBodyRotation(vehicle, lerpedYaw, partialTick);
                GlStateManager.rotate(180.0f - bodyRotation, 0, 1, 0);
                RenderUtils.prepMatrixForLocator(list);
                GlStateManager.rotate(-(180.0f - bodyRotation), 0, 1, 0);
                double myRidingOffset = (-vehicle.getMountedYOffset()) - entity.getYOffset();
                // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
                if (((entity instanceof EntityPlayer) && PlayerCapability.get(entity).isPresent())) {
                    myRidingOffset -= 0.5d;
                }
                GlStateManager.translate(0.0d, myRidingOffset, 0.0d);
            });
        }
    }

    /**
     * Renders the entity in the animation test preview screen.
     */
    public static void renderEntityPreview(float x, float y, float scale, float pitch, float yaw, float partialTick, AnimatableEntity animatableEntity, GeoReplacedEntityRenderer renderer, boolean renderGround) {
        setPreviewMode(true);
        EntityLivingBase livingEntity = (EntityLivingBase) animatableEntity.getEntity();

        // Set up the modelview matrix for preview
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 1250.0d);
        GlStateManager.scale(1.0f, 1.0f, -1.0f);

        // Apply preview transforms
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0d, 0.0d, 1000.0d);
        GlStateManager.scale(scale, scale, scale);
        GlStateManager.translate(0.0d, 0.8d, 0.0d);

        // Rotation: Z=180 then X=(-10+pitch)
        GlStateManager.rotate(180.0f, 0, 0, 1);
        GlStateManager.rotate((-10.0f) + pitch, 1, 0, 0);

        // Save and set entity rotation
        float oldBodyRot = livingEntity.renderYawOffset;
        float oldBodyRotO = livingEntity.prevRenderYawOffset;
        float oldYRot = livingEntity.rotationYaw;
        float oldYRotO = livingEntity.prevRotationYaw;
        float oldXRot = livingEntity.rotationPitch;
        float oldXRotO = livingEntity.prevRotationPitch;
        float oldHeadRotO = livingEntity.prevRotationYawHead;
        float oldHeadRot = livingEntity.rotationYawHead;
        livingEntity.renderYawOffset = -yaw;
        livingEntity.prevRenderYawOffset = -yaw;
        livingEntity.rotationYaw = 180.0f;
        livingEntity.prevRotationYaw = 180.0f;
        livingEntity.rotationPitch = 0.0f;
        livingEntity.prevRotationPitch = 0.0f;
        livingEntity.rotationYawHead = -yaw;
        livingEntity.prevRotationYawHead = -yaw;

        // Set up lighting for inventory-style rendering
        GlStateManager.enableLighting();
        // TODO: set up proper inventory lighting in 1.12.2

        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        renderManager.setRenderShadow(false);

        // Animation-specific transforms
        AnimationTracker animationTracker = ((IPreviewAnimatable) animatableEntity).getAnimationStateMachine();
        if (animationTracker.isCurrentAnimation("sleep")) {
            GlStateManager.rotate(yaw - 90.0f, 0, 1, 0);
            GlStateManager.translate(0.5d, 0.5625d, 0.0d);
        }
        if (animationTracker.isCurrentAnimation("sneak") || animationTracker.isCurrentAnimation("sneaking")) {
            // Sneaking visual handled by entity state
        }
        if (animationTracker.isCurrentAnimation("sit")) {
            GlStateManager.translate(0.0d, -0.5d, 0.0d);
        }
        if (animationTracker.isCurrentAnimation("ride")) {
            GlStateManager.translate(0.0d, 0.85d, 0.0d);
        }
        if (animationTracker.isCurrentAnimation("ride_pig")) {
            GlStateManager.translate(0.0d, 0.3125d, 0.0d);
        }
        if (animationTracker.isCurrentAnimation("boat")) {
            GlStateManager.translate(0.0d, -0.45d, 0.0d);
        }

        try {
            renderVehicleForAnimation(yaw, animatableEntity, partialTick, renderManager);
            // Render ground preview if requested
            if (renderGround) {
                renderGroundPreview(scale, pitch, yaw);
            }
            renderer.renderEntity((LivingAnimatable) animatableEntity, 0.0f, partialTick, 15728880);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }

        // Restore state
        renderManager.setRenderShadow(true);
        livingEntity.renderYawOffset = oldBodyRot;
        livingEntity.prevRenderYawOffset = oldBodyRotO;
        livingEntity.rotationYaw = oldYRot;
        livingEntity.prevRotationYaw = oldYRotO;
        livingEntity.rotationPitch = oldXRot;
        livingEntity.prevRotationPitch = oldXRotO;
        livingEntity.prevRotationYawHead = oldHeadRotO;
        livingEntity.rotationYawHead = oldHeadRot;

        GlStateManager.popMatrix(); // preview transforms
        GlStateManager.popMatrix(); // modelview setup
        GlStateManager.disableLighting();
        setPreviewMode(false);
    }

    private static void renderGroundPreview(float scale, float pitch, float yaw) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0d, 0.0d, 1000.0d);
        GlStateManager.scale(scale, scale, scale);
        GlStateManager.translate(0.0d, 0.8d, 0.0d);
        GlStateManager.rotate(180.0f, 0, 0, 1);
        GlStateManager.rotate((-10.0f) + pitch, 1, 0, 0);
        GlStateManager.rotate(yaw, 0, 1, 0);
        GlStateManager.translate(-1.5d, -1.0d, -2.5d);

        Minecraft mc = Minecraft.getMinecraft();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                GlStateManager.translate(0.0f, 0.0f, 1.0f);
                // In 1.12.2, we'd render blocks differently - simplified here
            }
            GlStateManager.translate(1.0f, 0.0f, -3.0f);
        }

        GlStateManager.popMatrix();
    }

    private static void renderVehicleForAnimation(float yaw, AnimatableEntity animatableEntity, float partialTick, RenderManager renderManager) throws ExecutionException {
        Entity entity = animatableEntity.getEntity();
        AnimationTracker animationTracker = ((IPreviewAnimatable) animatableEntity).getAnimationStateMachine();

        Entity vehicleEntity = null;
        if (animationTracker.isCurrentAnimation("ride")) {
            vehicleEntity = AnimatableCacheUtil.ENTITIES_CACHE.get(EntityList.getKey(EntityHorse.class), () -> new EntityHorse(entity.world));
        } else if (animationTracker.isCurrentAnimation("ride_pig")) {
            vehicleEntity = AnimatableCacheUtil.ENTITIES_CACHE.get(EntityList.getKey(EntityPig.class), () -> new EntityPig(entity.world));
        } else if (animationTracker.isCurrentAnimation("boat")) {
            vehicleEntity = AnimatableCacheUtil.ENTITIES_CACHE.get(EntityList.getKey(EntityBoat.class), () -> new EntityBoat(entity.world));
        }

        if (vehicleEntity != null) {
            renderVehicleEntity(yaw, entity, renderManager, vehicleEntity, partialTick);
        }
    }

    private static void renderVehicleEntity(float yaw, Entity riderEntity, RenderManager renderManager, Entity vehicleEntity, float partialTick) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(yaw, 0, 1, 0);
        // In 1.12.2, render the vehicle entity
        renderManager.renderEntity(vehicleEntity, 0.0d, (-vehicleEntity.getMountedYOffset()) - riderEntity.getYOffset(), 0.0d, 0.0f, partialTick, false);
        GlStateManager.popMatrix();
    }

    /**
     * Renders the model preview on the model selection page.
     */
    public static <T extends EntityLivingBase, TAnimatable extends LivingAnimatable<T>> void renderLivingEntityPreview(float x, float y, float scale, float partialTick, TAnimatable animatable, GeoReplacedEntityRenderer<T, TAnimatable> renderer, boolean disablePreviewRotation, boolean hideEquipment) {
        ItemStack[] savedEquipment;
        setPreviewMode(true);
        EntityLivingBase livingEntity = animatable.getEntity();

        // Set up modelview matrix
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 1050.0d);
        GlStateManager.scale(1.0f, 1.0f, -1.0f);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0d, disablePreviewRotation ? 5.5d : 0.0d, 1000.0d);
        GlStateManager.scale(scale, scale, scale);
        GlStateManager.rotate(180.0f, 0, 0, 1);
        GlStateManager.rotate(disablePreviewRotation ? 0.0f : -10.0f, 1, 0, 0);

        // Save and set entity rotation
        float oldBodyRot = livingEntity.renderYawOffset;
        float oldBodyRotO = livingEntity.prevRenderYawOffset;
        float oldYRot = livingEntity.rotationYaw;
        float oldYRotO = livingEntity.prevRotationYaw;
        float oldXRot = livingEntity.rotationPitch;
        float oldXRotO = livingEntity.prevRotationPitch;
        float oldHeadRotO = livingEntity.prevRotationYawHead;
        float oldHeadRot = livingEntity.rotationYawHead;

        // Hide equipment if requested
        if (hideEquipment && (livingEntity instanceof EntityPlayer)) {
            EntityPlayer player = (EntityPlayer) livingEntity;
            savedEquipment = new ItemStack[EntityEquipmentSlot.values().length];
            int slotIndex = 0;
            for (EntityEquipmentSlot equipmentSlot : EntityEquipmentSlot.values()) {
                savedEquipment[slotIndex] = player.getItemStackFromSlot(equipmentSlot);
                player.setItemStackToSlot(equipmentSlot, ItemStack.EMPTY);
                slotIndex++;
            }
        } else {
            savedEquipment = null;
        }

        float previewYaw = disablePreviewRotation ? 180.0f : 200.0f;
        livingEntity.renderYawOffset = previewYaw;
        livingEntity.prevRenderYawOffset = previewYaw;
        livingEntity.rotationYaw = previewYaw;
        livingEntity.prevRotationYaw = previewYaw;
        livingEntity.rotationPitch = 0.0f;
        livingEntity.prevRotationPitch = 0.0f;
        livingEntity.rotationYawHead = livingEntity.rotationYaw;
        livingEntity.prevRotationYawHead = livingEntity.rotationYaw;

        Entity vehicle = livingEntity.getRidingEntity();
        if (vehicle instanceof EntityLivingBase) {
            float vehicleYaw = vehicle.rotationYaw;
            GlStateManager.rotate(vehicleYaw - previewYaw, 0, 1, 0);
            livingEntity.rotationYawHead = vehicleYaw;
            livingEntity.prevRotationYawHead = vehicleYaw;
        }

        // Set up lighting
        GlStateManager.enableLighting();

        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        renderManager.setRenderShadow(false);

        renderer.renderEntity(animatable, 0.0f, partialTick, 15728880);

        renderManager.setRenderShadow(true);

        // Restore entity rotation
        livingEntity.renderYawOffset = oldBodyRot;
        livingEntity.prevRenderYawOffset = oldBodyRotO;
        livingEntity.rotationYaw = oldYRot;
        livingEntity.prevRotationYaw = oldYRotO;
        livingEntity.rotationPitch = oldXRot;
        livingEntity.prevRotationPitch = oldXRotO;
        livingEntity.prevRotationYawHead = oldHeadRotO;
        livingEntity.rotationYawHead = oldHeadRot;

        // Restore equipment
        if (savedEquipment != null) {
            EntityPlayer player = (EntityPlayer) livingEntity;
            int slotIndex = 0;
            for (EntityEquipmentSlot equipmentSlot : EntityEquipmentSlot.values()) {
                player.setItemStackToSlot(equipmentSlot, savedEquipment[slotIndex]);
                slotIndex++;
            }
        }

        GlStateManager.popMatrix(); // preview transforms
        GlStateManager.popMatrix(); // modelview setup
        GlStateManager.disableLighting();
        setPreviewMode(false);
    }

    /**
     * Renders the paper-doll player overlay on the HUD.
     */
    public static void renderPlayerOverlay(EntityPlayerSP localPlayer, double x, double y, float scale, float yawOffset, int zDepth, float partialTick) {
        setExtraPlayerMode(true);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + (scale * 0.5d), y + (scale * 2.0f), 0.0d);
        GlStateManager.scale(1.0f, 1.0f, -1.0f);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, 0.0f, -zDepth);
        GlStateManager.scale(scale, scale, scale);

        GlStateManager.rotate(180.1f, 0, 0, 1);
        float bodyYaw = localPlayer.prevRenderYawOffset + (localPlayer.renderYawOffset - localPlayer.prevRenderYawOffset) * partialTick + yawOffset - 180.0f;
        GlStateManager.rotate(bodyYaw, 0, 1, 0);

        // Set up lighting
        GlStateManager.enableLighting();

        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        renderManager.setRenderShadow(false);

        renderManager.renderEntity(localPlayer, 0.0d, 0.0d, 0.0d, 0.0f, partialTick, false);

        renderManager.setRenderShadow(true);

        GlStateManager.popMatrix(); // inner transforms
        GlStateManager.popMatrix(); // outer transforms
        GlStateManager.disableLighting();
        setExtraPlayerMode(false);
    }
}
