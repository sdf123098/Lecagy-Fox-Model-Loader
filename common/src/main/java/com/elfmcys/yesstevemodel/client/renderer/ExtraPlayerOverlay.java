package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.client.gui.ExtraPlayerRenderScreen;
import com.elfmcys.yesstevemodel.config.ExtraPlayerRenderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.entity.EntityPlayerSP;

public class ExtraPlayerOverlay implements HudOverlay {
    @Override
    public void render(FontRenderer fontRenderer, float partialTick, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP localPlayer = minecraft.player;
        if (ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER || localPlayer == null || (minecraft.currentScreen instanceof ExtraPlayerRenderScreen)) {
            return;
        }
        ModelPreviewRenderer.renderPlayerOverlay(localPlayer, (double) ExtraPlayerRenderConfig.PLAYER_POS_X, (double) ExtraPlayerRenderConfig.PLAYER_POS_Y, (float) ExtraPlayerRenderConfig.PLAYER_SCALE, (float) ExtraPlayerRenderConfig.PLAYER_YAW_OFFSET, -500, partialTick);
    }
}
