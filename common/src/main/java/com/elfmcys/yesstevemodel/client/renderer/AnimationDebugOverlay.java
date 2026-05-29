package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.molang.MolangWatchRegistry;
import com.elfmcys.yesstevemodel.geckolib3.core.controller.IAnimationController;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Objects;

public class AnimationDebugOverlay {

    private static final MolangWatchRegistry MOLANG_WATCH = new MolangWatchRegistry();
    private static final ReferenceArrayList<String> DEBUG_LINES = new ReferenceArrayList<>();
    private static WeakReference<GeoEntity<?>> activeModel = null;

    public static HudOverlay createOverlay() {
        return (fontRenderer, partialTick, screenWidth, screenHeight) -> {
            renderOverlay(fontRenderer, screenWidth, screenHeight);
        };
    }

    public static MolangWatchRegistry getMolangWatch() {
        return MOLANG_WATCH;
    }

    public static boolean isDebugActive() {
        return getActiveModel() != null;
    }

    public static boolean tryUpdateFromHitResult() {
        Minecraft mc = Minecraft.getMinecraft();
        RayTraceResult hitResult = mc.objectMouseOver;
        if (hitResult != null && hitResult.typeOfHit == RayTraceResult.Type.ENTITY && hitResult.entityHit != null) {
            return tryUpdateFromEntity(hitResult.entityHit);
        }
        return tryUpdateFromLocalPlayer();
    }

    public static boolean tryUpdateFromLocalPlayer() {
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (localPlayer != null) {
            PlayerCapability.get(localPlayer).ifPresent(cap -> setActiveModel(cap));
            return true;
        }
        clearActiveModel();
        return false;
    }

    public static boolean tryUpdateFromEntity(Entity entity) {
        Optional<?> capability;
        if (entity instanceof EntityPlayer) {
            capability = PlayerCapability.get(entity);
        } else if (entity instanceof net.minecraft.entity.projectile.EntityThrowable || entity instanceof net.minecraft.entity.projectile.EntityArrow) {
            capability = ProjectileCapability.get(entity);
        } else {
            capability = VehicleCapability.get(entity);
        }
        return capability.map(cap -> {
            setActiveModel((GeoEntity<?>) cap);
            return true;
        }).orElseGet(() -> {
            clearActiveModel();
            return false;
        });
    }

    public static void setActiveModel(GeoEntity<?> geoEntity) {
        clearActiveModel();
        activeModel = new WeakReference<>(geoEntity);
        geoEntity.setBoneLookup(MOLANG_WATCH);
        Entity entity = geoEntity.getEntity();
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (localPlayer != null) {
            ITextComponent msg = new TextComponentTranslation("message.yes_steve_model.model.debug_animation.true");
            msg.appendText(" -> ");
            ITextComponent customName = entity.getCustomNameTag().isEmpty() ? entity.getDisplayName() : new TextComponentString(entity.getCustomNameTag());
            msg.appendSibling(customName);
            localPlayer.sendMessage(msg);
        }
    }

    public static void clearActiveModel() {
        if (activeModel != null) {
            GeoEntity<?> geoEntity = activeModel.get();
            if (geoEntity != null) {
                geoEntity.setBoneLookup(null);
            }
            activeModel = null;
            EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
            if (localPlayer != null) {
                localPlayer.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.false"));
            }
        }
    }

    public static void addDebugLine(String str) {
        DEBUG_LINES.add(0, str);
    }

    public static void clearDebugLines() {
        DEBUG_LINES.clear();
    }

    @Nullable
    public static GeoEntity<?> getActiveModel() {
        if (activeModel != null) {
            GeoEntity<?> geoEntity = activeModel.get();
            if (geoEntity != null && geoEntity.isDebugMode()) {
                return geoEntity;
            }
            clearActiveModel();
            return null;
        }
        return null;
    }

    public static void renderOverlay(FontRenderer font, int screenWidth, int screenHeight) {
        GeoEntity<?> geoEntity = getActiveModel();
        if (geoEntity == null) return;

        int[] currentY = {5};
        MOLANG_WATCH.forEachEntry((molangKey, molangValue) -> {
            renderDebugLine(font, currentY, molangKey, molangValue, screenWidth, screenHeight);
        });
        DEBUG_LINES.forEach(str -> {
            IAnimationController controller = geoEntity.getAnimationData().getAnimationControllerByName(str);
            renderDebugLine(font, currentY, str, controller != null ? controller.getCurrentAnimation() : "(N/A)", screenWidth, screenHeight);
        });
    }

    private static void renderDebugLine(FontRenderer font, int[] currentY, String key, String value, int screenWidth, int screenHeight) {
        int bgColor = ((currentY[0] - 5) % 20 == 0) ? -1068478384 : -1068474288;
        Gui.drawRect(2, currentY[0] - 1, screenWidth, currentY[0] + 9, bgColor);
        font.drawString(key, 5, currentY[0], 16777215);
        font.drawString(value, screenWidth / 2, currentY[0], 16777215);
        currentY[0] = currentY[0] + 10;
    }
}
