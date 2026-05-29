package com.elfmcys.yesstevemodel.geckolib3.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;

@SuppressWarnings({"unchecked"})
public class AnimationUtils {
    public static float convertTicksToSeconds(float ticks) {
        return ticks / 20;
    }

    public static float convertSecondsToTicks(float seconds) {
        return seconds * 20;
    }

    public static <T extends Entity> Render<T> getRenderer(T entity) {
        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        return (Render<T>) renderManager.getEntityRenderObject(entity);
    }
}
