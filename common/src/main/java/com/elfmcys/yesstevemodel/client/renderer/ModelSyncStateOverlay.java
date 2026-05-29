package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.config.LoadingStateConfig;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.client.resources.I18n;

public class ModelSyncStateOverlay implements HudOverlay {

    private static final int BAR_WIDTH = 150;
    private static final int BAR_HEIGHT = 10;
    private static final int BAR_BG = 0xFF555555;

    private static float animatedProgress = 0.0f;
    private static long lastFrameNanos = 0L;
    private static float shimmerPhase = 0.0f;

    @Override
    public void render(FontRenderer font, float partialTick, int screenWidth, int screenHeight) {
        int textX;
        int textY;
        int barX;
        int barY;

        if (LoadingStateConfig.DISABLE_LOADING_STATE_SCREEN) {
            return;
        }

        switch (LoadingStateConfig.LOADING_STATE_POSITION) {
            case TOP_LEFT:
                textX = 10; textY = 10; barX = 10; barY = 22;
                break;
            case TOP_CENTER:
                textX = screenWidth / 2; textY = 10; barX = (screenWidth - 150) / 2; barY = 22;
                break;
            case TOP_RIGHT:
                textX = screenWidth - 10; textY = 10; barX = (screenWidth - 10) - 150; barY = 22;
                break;
            case BOTTOM_LEFT:
                textX = 10; textY = screenHeight - 30; barX = 10; barY = (screenHeight - 8) - 10;
                break;
            case BOTTOM_CENTER:
                textX = screenWidth / 2; textY = screenHeight - 85; barX = (screenWidth - 150) / 2; barY = (screenHeight - 63) - 10;
                break;
            case BOTTOM_RIGHT:
                textX = screenWidth - 10; textY = screenHeight - 30; barX = (screenWidth - 10) - 150; barY = (screenHeight - 8) - 10;
                break;
            default:
                textX = screenWidth / 2; textY = 10; barX = (screenWidth - 150) / 2; barY = 22;
                break;
        }

        ClientModelManager.SyncStatus syncStatus = ClientModelManager.getSyncStatus();

        if (syncStatus.getCurrentState() == ClientModelManager.SyncState.IDLE) {
            int pendingModelCount = ClientModelManager.getPendingModelCount();
            if (pendingModelCount > 0) {
                int loadedModelCount = ClientModelManager.getModelAssemblyMap().size();
                int totalModelCount = loadedModelCount + pendingModelCount;
                String loadingText = I18n.format("gui.yes_steve_model.sync_hint.title") + TextFormatting.YELLOW + I18n.format("gui.yes_steve_model.sync_hint.loading_models", pendingModelCount, totalModelCount);
                renderSyncText(font, loadingText, textX, textY, screenWidth);
                drawAnimatedBar(barX, barY, (float) loadedModelCount / totalModelCount, 0xFFFFD11A, true);
            } else {
                resetAnimation();
            }
            return;
        }

        String prefixText = I18n.format("gui.yes_steve_model.sync_hint.title");

        switch (syncStatus.getCurrentState()) {
            case WAITING:
                prefixText += TextFormatting.AQUA + I18n.format("gui.yes_steve_model.sync_hint.waiting");
                resetAnimation();
                break;
            case LOADING:
                prefixText += TextFormatting.GOLD + I18n.format("gui.yes_steve_model.sync_hint.loading");
                resetAnimation();
                break;
            case PREPARING:
                prefixText += TextFormatting.LIGHT_PURPLE + I18n.format("gui.yes_steve_model.sync_hint.preparing");
                resetAnimation();
                break;
            case SYNCING:
                if (syncStatus.getSyncedModels() == 0) {
                    prefixText += TextFormatting.RED + I18n.format("gui.yes_steve_model.sync_hint.syncing");
                    resetAnimation();
                } else {
                    prefixText += TextFormatting.GREEN + String.format("%s/%s", syncStatus.getSyncedModels(), syncStatus.getTotalModels());
                    drawAnimatedBar(barX, barY, (float) syncStatus.getSyncedModels() / syncStatus.getTotalModels(), 0xFF55FF55, true);
                }
                break;
        }
        renderSyncText(font, prefixText, textX, textY, screenWidth);
    }

    private static void drawAnimatedBar(int x, int y, float target, int fgColor, boolean shimmer) {
        long now = System.nanoTime();
        if (lastFrameNanos == 0L) lastFrameNanos = now;
        float dt = Math.min(0.1f, (now - lastFrameNanos) / 1.0e9f);
        lastFrameNanos = now;
        float lerp = 1.0f - (float) Math.exp(-dt * 12.0f);
        target = Math.max(0.0f, Math.min(1.0f, target));
        animatedProgress += (target - animatedProgress) * lerp;
        if (Math.abs(target - animatedProgress) < 0.001f) animatedProgress = target;
        shimmerPhase = (shimmerPhase + dt * 1.2f) % 1.0f;

        Gui.drawRect(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BAR_BG);
        int fillW = Math.round(animatedProgress * BAR_WIDTH);
        if (fillW > 0) {
            Gui.drawRect(x, y, x + fillW, y + BAR_HEIGHT, fgColor);
            int highlight = (fgColor & 0x00FFFFFF) | 0x60000000;
            Gui.drawRect(x, y, x + fillW, y + 1, lighten(fgColor));
            if (shimmer && fillW > 8) {
                int shimmerX = x + Math.round(shimmerPhase * fillW);
                int shimmerW = Math.min(12, fillW - (shimmerX - x));
                if (shimmerW > 0) {
                    Gui.drawRect(shimmerX, y, shimmerX + shimmerW, y + BAR_HEIGHT, highlight);
                }
            }
        }
    }

    private static int lighten(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >> 16) & 0xFF) + 60);
        int gn = Math.min(255, ((argb >> 8) & 0xFF) + 60);
        int b = Math.min(255, (argb & 0xFF) + 60);
        return (a << 24) | (r << 16) | (gn << 8) | b;
    }

    private static void resetAnimation() {
        animatedProgress = 0.0f;
        lastFrameNanos = 0L;
        shimmerPhase = 0.0f;
    }

    private void renderSyncText(FontRenderer font, String text, int baseX, int textY, int screenWidth) {
        int textWidth = font.getStringWidth(text);
        int drawX;
        switch (LoadingStateConfig.LOADING_STATE_POSITION) {
            case TOP_LEFT:
            case BOTTOM_LEFT: drawX = baseX; break;
            case TOP_CENTER:
            case BOTTOM_CENTER: drawX = (screenWidth - textWidth) / 2; break;
            case TOP_RIGHT:
            case BOTTOM_RIGHT: drawX = baseX - textWidth; break;
            default: drawX = baseX; break;
        }
        font.drawString(text, drawX, textY, 16777215);
    }
}
