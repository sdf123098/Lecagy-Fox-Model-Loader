package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.config.ExtraPlayerRenderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

public class ExtraPlayerRenderScreen extends GuiScreen {

    private static final char RESET_KEY = 'r';
    private static final int RESET_BUTTON_ID = 0;
    private static final int TOGGLE_RENDER_ID = 1;

    private int mouseStartX;

    private int mouseStartY;

    private float rotationX;

    private float rotationY;

    private boolean isDragging;

    private boolean isRightDragging;

    private int offsetX;

    private int offsetY;

    private boolean renderToggleSelected;

    private int prevMouseX;

    private int prevMouseY;

    public ExtraPlayerRenderScreen() {
        this.isDragging = false;
        this.isRightDragging = false;
        this.offsetX = 5;
        this.offsetY = 1;
        this.mouseStartX = ExtraPlayerRenderConfig.PLAYER_POS_X;
        this.mouseStartY = ExtraPlayerRenderConfig.PLAYER_POS_Y;
        this.rotationX = (float) ExtraPlayerRenderConfig.PLAYER_SCALE;
        this.rotationY = (float) ExtraPlayerRenderConfig.PLAYER_YAW_OFFSET;
        if (PauseScreenButtonBuilder.isServerConnected()) {
            this.offsetX = 16;
            this.offsetY = 0;
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        int i = -30;
        if (PauseScreenButtonBuilder.isServerConnected()) {
            this.buttonList.add(new GuiButton(RESET_BUTTON_ID, (this.width / 2) - 50, this.height - 35, 100, 30, I18n.format("controls.reset")));
            i = -60;
        }
        this.renderToggleSelected = ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER;
        String toggleText = I18n.format("gui.yes_steve_model.hide_or_show");
        int iWidth = this.fontRenderer.getStringWidth(toggleText) + 24;
        String toggleLabel = (this.renderToggleSelected ? "§a[x] " : "[ ] ") + toggleText;
        this.buttonList.add(new GuiButton(TOGGLE_RENDER_ID, (this.width - iWidth) / 2, this.height + i, iWidth, 20, toggleLabel));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == RESET_BUTTON_ID) {
            resetTransform();
        } else if (button.id == TOGGLE_RENDER_ID) {
            this.renderToggleSelected = !this.renderToggleSelected;
            ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER = this.renderToggleSelected;
            String toggleText = I18n.format("gui.yes_steve_model.hide_or_show");
            button.displayString = (this.renderToggleSelected ? "§a[x] " : "[ ] ") + toggleText;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        int boxLeft = this.mouseStartX;
        int boxTop = this.mouseStartY;
        int boxRight = (int) (boxLeft + this.rotationX);
        int boxBottom = (int) (boxTop + (this.rotationX * 2.0f));

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, 0.0f, (-500.0f) - ((50.0f * this.rotationX) / 40.0f));

        drawVerticalLine((this.width / 2) - 1, -2, this.height + 2, -1610612737);
        drawHorizontalLine(-2, this.width + 2, (this.height / 2) - 1, -1610612737);
        drawVerticalLine(10, -2, this.height + 2, -1610612737);
        drawVerticalLine(this.width - 10, -2, this.height + 2, -1610612737);
        drawHorizontalLine(-2, this.width + 2, 10, -1610612737);
        drawHorizontalLine(-2, this.width + 2, this.height - 10, -1610612737);

        drawVerticalLine(boxLeft, boxTop, boxBottom, -65536);
        drawVerticalLine(boxRight, boxTop, boxBottom, -65536);
        drawHorizontalLine(boxLeft, boxRight, boxTop, -65536);
        drawHorizontalLine(boxLeft, boxRight, boxBottom, -65536);

        this.drawGradientRect(boxLeft, boxTop, boxRight, boxBottom, 1342177279, 1342177279);
        this.drawGradientRect(boxLeft - this.offsetX, boxTop - this.offsetX, boxLeft + this.offsetX, boxTop + this.offsetX, -16711777, -16711777);
        this.drawGradientRect(boxRight - this.offsetX, boxBottom - this.offsetX, boxRight + this.offsetX, boxBottom + this.offsetX, -16777057, -16777057);

        int tipY = 15;
        for (String line : this.fontRenderer.listFormattedStringToWidth(I18n.format("gui.yes_steve_model.extra_player_render.tips"), 500)) {
            this.fontRenderer.drawString(line, (this.width - 15) - this.fontRenderer.getStringWidth(line), tipY, 16777215);
            tipY += 10;
        }

        GlStateManager.popMatrix();

        if (Minecraft.getMinecraft().player != null && !ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER) {
            // TODO: ModelPreviewRenderer.renderPlayerOverlay needs to be updated for 1.12.2 (no GuiGraphics)
            // ModelPreviewRenderer.renderPlayerOverlay(Minecraft.getMinecraft().player, this.mouseStartX, this.mouseStartY, this.rotationX, this.rotationY, -500, partialTick);
        }
        super.drawScreen(mouseX, mouseY, partialTick);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        this.prevMouseX = mouseX;
        this.prevMouseY = mouseY;
        boolean inLeftHandleX = (this.mouseStartX - this.offsetX) < mouseX && mouseX < (this.mouseStartX + this.offsetX);
        boolean inLeftHandleY = (this.mouseStartY - this.offsetX) < mouseY && mouseY < (this.mouseStartY + this.offsetX);
        if (mouseButton == 0 && inLeftHandleX && inLeftHandleY) {
            this.isDragging = true;
        }
        int rightHandleX = (int) (this.mouseStartX + this.rotationX);
        int rightHandleY = (int) (this.mouseStartY + (this.rotationX * 2.0f));
        boolean inRightHandleX = (rightHandleX - this.offsetX) < mouseX && mouseX < (rightHandleX + this.offsetX);
        boolean inRightHandleY = (rightHandleY - this.offsetX) < mouseY && mouseY < (rightHandleY + this.offsetX);
        if (mouseButton == 0 && inRightHandleX && inRightHandleY) {
            this.isRightDragging = true;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        this.isDragging = false;
        this.isRightDragging = false;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (this.isRightDragging) {
            this.rotationX = (float) Math.min(mouseX - this.mouseStartX, (mouseY - this.mouseStartY) / 2.0d);
            return;
        }
        if (this.isDragging) {
            this.mouseStartX = mouseX;
            this.mouseStartY = mouseY;
            return;
        }
        if (clickedMouseButton == this.offsetY) {
            int dragX = mouseX - this.prevMouseX;
            this.rotationY += (float) (dragX * 2.0d);
            this.prevMouseX = mouseX;
            this.prevMouseY = mouseY;
            return;
        }
        this.prevMouseX = mouseX;
        this.prevMouseY = mouseY;
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (Character.toLowerCase(typedChar) == RESET_KEY && isAltKeyDown()) {
            resetTransform();
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void resetTransform() {
        this.mouseStartX = 10;
        this.mouseStartY = 10;
        this.rotationX = 40.0f;
        this.rotationY = 5.0f;
    }

    @Override
    public void onGuiClosed() {
        ExtraPlayerRenderConfig.PLAYER_POS_X = this.mouseStartX;
        ExtraPlayerRenderConfig.PLAYER_POS_Y = this.mouseStartY;
        ExtraPlayerRenderConfig.PLAYER_SCALE = (double) this.rotationX;
        ExtraPlayerRenderConfig.PLAYER_YAW_OFFSET = (double) this.rotationY;
        super.onGuiClosed();
    }
}
