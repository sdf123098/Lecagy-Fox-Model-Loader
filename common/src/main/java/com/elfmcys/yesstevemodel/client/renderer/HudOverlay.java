package com.elfmcys.yesstevemodel.client.renderer;

import net.minecraft.client.gui.FontRenderer;

@FunctionalInterface
public interface HudOverlay {
    void render(FontRenderer fontRenderer, float partialTick, int screenWidth, int screenHeight);
}
