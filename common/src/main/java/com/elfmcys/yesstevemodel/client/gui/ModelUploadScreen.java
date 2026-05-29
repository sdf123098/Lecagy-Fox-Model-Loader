package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.client.gui.button.FlatColorButton;
import com.elfmcys.yesstevemodel.client.upload.ModelUploadSession;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.TextComponentString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ModelUploadScreen extends GuiScreen implements ModelUploadSession.Listener {
    private final GuiScreen parentScreen;
    private long lastFlashTime = 0L;
    private String error = "";
    private float displayedProgress = 0f;
    private float prevProgressTarget = -1f;

    public ModelUploadScreen(GuiScreen parent) {
        this.parentScreen = parent;
    }

    private static void drawBorder(int x1, int y1, int x2, int y2, int w, int color) {
        Gui.drawRect(x1, y1, x2, y1 + w, color);
        Gui.drawRect(x1, y2 - w, x2, y2, color);
        Gui.drawRect(x1, y1, x1 + w, y2, color);
        Gui.drawRect(x2 - w, y1, x2, y2, color);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        ModelUploadSession.addListener(this);
        this.buttonList.add(new FlatColorButton(this.width - 70, 10, 60, 18, "Back", () -> Minecraft.getMinecraft().displayGuiScreen(this.parentScreen)));
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        ModelUploadSession.removeListener(this);
        ModelUploadSession.clearIfTerminal();
    }

    @Override
    public void onSessionUpdate(ModelUploadSession session) {
    }

    public void onFilesDrop(List<Path> paths) {
        if (paths.isEmpty()) {
            return;
        }
        this.error = "";
        this.lastFlashTime = System.currentTimeMillis();
        Path path = paths.get(0);
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(".ysm")) {
            this.error = "Invalid file type, expected .ysm";
            return;
        }
        ModelUploadSession existing = ModelUploadSession.getInstance();
        if (existing != null && !existing.isTerminal()) {
            this.error = "Upload already in progress";
            return;
        }
        byte[] data;
        try {
            data = Files.readAllBytes(path);
        } catch (IOException e) {
            this.error = "Failed to read file: " + e.getMessage();
            return;
        }
        String stem = fileName.substring(0, fileName.length() - 4);
        String modelId = stem.toLowerCase();
        if (modelId.isEmpty()) {
            this.error = "Cannot derive a valid model id from filename: " + stem;
            return;
        }
        String err = ModelUploadSession.start(modelId, data);
        if (err != null) {
            this.error = err;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        Gui.drawRect(0, 0, this.width, this.height, 0xC0000000);

        long sinceFlash = System.currentTimeMillis() - this.lastFlashTime;
        int borderColor;
        int borderWidth;
        if (sinceFlash < 900) {
            float t = 1f - (float) sinceFlash / 900;
            int alpha = Math.min(255, Math.max(0, (int) (255 * t)));
            borderColor = (alpha << 24) | 0x00FFC107;
            borderWidth = 4;
        } else {
            borderColor = 0x66808080;
            borderWidth = 2;
        }
        drawBorder(0, 0, this.width, this.height, borderWidth, borderColor);

        ModelUploadSession session = ModelUploadSession.getInstance();
        if (session == null) {
            renderEmptyState();
        } else {
            renderSessionState(session);
        }

        if (!this.error.isEmpty()) {
            FontRenderer font = this.fontRenderer;
            int w = font.getStringWidth(this.error);
            font.drawStringWithShadow(TextFormatting.RED + this.error, (this.width - w) / 2.0f, this.height - 60, 0xFFFFFFFF);
        }

        super.drawScreen(mouseX, mouseY, partialTick);
    }

    private void renderEmptyState() {
        FontRenderer font = this.fontRenderer;
        int cx = this.width / 2;
        int cy = this.height / 2;

        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy - 14, 0);
        GlStateManager.scale(2.0f, 2.0f, 1.0f);
        String mainText = "Drag a YSM file into this window";
        int mw = font.getStringWidth(mainText);
        font.drawString(mainText, -mw / 2, 0, 0xFFFFFFFF);
        GlStateManager.popMatrix();

        String subText = "Require standalone ysm model file.";
        int sw = font.getStringWidth(subText);
        font.drawString(subText, cx - sw / 2, cy + 22, 0xFFAAAAAA);

        if (ModelUploadSession.hasServerLimits()) {
            String limit = "Size limit: " + ModelUploadSession.formatBytes(ModelUploadSession.getLastMaxTotalBytes());
            int lw = font.getStringWidth(limit);
            font.drawString(limit, cx - lw / 2, cy + 36, 0xFFFFFFFF);
        }
    }

    private void renderSessionState(ModelUploadSession session) {
        FontRenderer font = this.fontRenderer;
        int cx = this.width / 2;
        int cy = this.height / 2;

        int color;
        switch (session.getState()) {
            case COMPLETED: color = 0xFF55FF55; break;
            case FAILED: color = 0xFFFF5555; break;
            default: color = 0xFFFFFF55; break;
        }
        String title = session.getMessage();
        int tw = font.getStringWidth(title);
        font.drawStringWithShadow(title, cx - tw / 2.0f, cy - 32, color);

        String modelId = session.getModelId();
        int sw = font.getStringWidth(modelId);
        font.drawStringWithShadow(modelId, cx - sw / 2.0f, cy - 16, 0xFFAAAAAA);

        int barW = 320;
        int barH = 14;
        int barX = cx - barW / 2;
        int barY = cy + 4;
        float target = session.getProgress();
        if (target < prevProgressTarget) {
            displayedProgress = target;
        }
        prevProgressTarget = target;
        displayedProgress += (target - displayedProgress) * 0.18f;
        if (Math.abs(target - displayedProgress) < 0.001f) {
            displayedProgress = target;
        }
        int fillW = (int) (barW * displayedProgress);
        int fillColor;
        if (session.getState() == ModelUploadSession.State.FAILED) {
            fillColor = 0xFFD23232;
        } else if (session.getState() == ModelUploadSession.State.COMPLETED) {
            fillColor = 0xFF4CAF50;
        } else {
            fillColor = 0xFFFFC107;
        }
        Gui.drawRect(barX, barY, barX + barW, barY + barH, 0xFF2A2A2A);
        if (fillW > 0) {
            Gui.drawRect(barX, barY, barX + fillW, barY + barH, fillColor);
        }
        if (session.getState() == ModelUploadSession.State.UPLOADING && fillW > 4) {
            long now = System.currentTimeMillis();
            int period = 1400;
            int travel = fillW + 40;
            int shimmerX = (int) (((now % period) / (float) period) * travel) - 20;
            int shimmerW = 24;
            int left = barX + Math.max(0, shimmerX);
            int right = barX + Math.min(fillW, shimmerX + shimmerW);
            if (right > left) {
                Gui.drawRect(left, barY + 1, right, barY + barH - 1, 0x55FFFFFF);
            }
        }
        // Border
        Gui.drawRect(barX, barY, barX + barW, barY + 1, -1);
        Gui.drawRect(barX, barY + barH - 1, barX + barW, barY + barH, -1);
        Gui.drawRect(barX, barY, barX + 1, barY + barH, -1);
        Gui.drawRect(barX + barW - 1, barY, barX + barW, barY + barH, -1);

        String stat = ModelUploadSession.formatBytes(session.getSentBytes()) + " / " + ModelUploadSession.formatBytes(session.getTotalBytes());
        int statW = font.getStringWidth(stat);
        font.drawString(stat, cx - statW / 2, barY + barH + 6, 0xFFAAAAAA);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
    }
}
