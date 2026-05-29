package com.elfmcys.yesstevemodel.util;

import net.minecraft.client.Minecraft;

public class InputUtil {

    public static boolean isPlayerReady() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.currentScreen != null || !org.lwjgl.input.Mouse.isGrabbed()) {
            return false;
        }
        return org.lwjgl.opengl.Display.isActive();
    }
}