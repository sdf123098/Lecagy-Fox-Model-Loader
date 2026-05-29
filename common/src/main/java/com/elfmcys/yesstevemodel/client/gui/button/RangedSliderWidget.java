package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

import java.text.DecimalFormat;

public class RangedSliderWidget extends GuiButton {

    protected static final ResourceLocation SLIDER_LOCATION = new ResourceLocation("minecraft", "textures/gui/slider.png");

    protected String prefix;
    protected String suffix;

    protected double value;
    protected double minValue;
    protected double maxValue;
    protected double stepSize;
    protected boolean drawString;
    private boolean canChangeValue;

    private final DecimalFormat format;

    public RangedSliderWidget(int x, int y, int width, int height, String prefix, String suffix, double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString) {
        super(-1, x, y, width, height, "");
        this.prefix = prefix;
        this.suffix = suffix;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.stepSize = Math.abs(stepSize);
        this.value = this.snapToNearest((currentValue - minValue) / (maxValue - minValue));
        this.drawString = drawString;

        if (stepSize == 0D) {
            precision = Math.min(precision, 4);
            StringBuilder builder = new StringBuilder("0");
            if (precision > 0) builder.append('.');
            while (precision-- > 0) builder.append('0');
            this.format = new DecimalFormat(builder.toString());
        } else if (Math.abs(this.stepSize - Math.floor(this.stepSize)) < 1e-6) {
            this.format = new DecimalFormat("0");
        } else {
            this.format = new DecimalFormat(Double.toString(this.stepSize).replaceAll("\\d", "0"));
        }

        this.updateMessage();
    }

    public RangedSliderWidget(int x, int y, int width, int height, String prefix, String suffix, double minValue, double maxValue, double currentValue, boolean drawString) {
        this(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, 1D, 0, drawString);
    }

    public double getValue() {
        return this.value * (maxValue - minValue) + minValue;
    }

    public void setValue(double value) {
        double oldValue = this.value;
        this.value = this.snapToNearest((value - this.minValue) / (this.maxValue - this.minValue));
        if (!(Math.abs(oldValue - this.value) < 1e-6)) this.applyValue();
        this.updateMessage();
    }

    public String getValueString() {
        return this.format.format(this.getValue());
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            this.setValueFromMouse(mouseX);
            this.canChangeValue = true;
            return true;
        }
        return false;
    }

    public void onDrag(int mouseX, int mouseY) {
        this.setValueFromMouse(mouseX);
    }

    public void onRelease(int mouseX, int mouseY) {
        this.canChangeValue = false;
    }

    public boolean handleKeyPress(int keyCode) {
        boolean flag = keyCode == Keyboard.KEY_LEFT;
        if (flag || keyCode == Keyboard.KEY_RIGHT) {
            if (this.minValue > this.maxValue) flag = !flag;
            float f = flag ? -1F : 1F;
            if (stepSize <= 0D) this.setSliderValue(this.value + (f / (this.width - 8)));
            else this.setValue(this.getValue() + f * this.stepSize);
            return true;
        }
        return false;
    }

    private void setValueFromMouse(int mouseX) {
        this.setSliderValue((double)(mouseX - (this.x + 4)) / (double)(this.width - 8));
    }

    private void setSliderValue(double value) {
        double oldValue = this.value;
        this.value = this.snapToNearest(value);
        if (!(Math.abs(oldValue - this.value) < 1e-6)) this.applyValue();
        this.updateMessage();
    }

    private double snapToNearest(double value) {
        if (stepSize <= 0D) return MathHelper.clamp(value, 0D, 1D);
        value = MathHelper.clamp(value, 0D, 1D) * (this.maxValue - this.minValue) + this.minValue;
        value = (stepSize * Math.round(value / stepSize));
        if (this.minValue > this.maxValue) value = MathHelper.clamp(value, this.maxValue, this.minValue);
        else value = MathHelper.clamp(value, this.minValue, this.maxValue);
        return (value - this.minValue) / (this.maxValue - this.minValue);
    }

    protected void updateMessage() {
        if (this.drawString) this.displayString = this.prefix + this.getValueString() + this.suffix;
        else this.displayString = "";
    }

    protected void applyValue() {}

    protected int getTextureY() {
        int i = !this.canChangeValue ? 1 : 0;
        return i * 20;
    }

    protected int getHandleTextureY() {
        int i = !this.hovered && !this.canChangeValue ? 2 : 3;
        return i * 20;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        mc.getTextureManager().bindTexture(SLIDER_LOCATION);
        drawScaledBorder(this.x, this.y, 0, getTextureY(), this.width, this.height, 200, 20, 2, 3, 2, 2);

        int handleX = this.x + (int)(this.value * (double)(this.width - 8));
        drawScaledBorder(handleX, this.y, 0, getHandleTextureY(), 8, this.height, 200, 20, 2, 3, 2, 2);

        int color = this.enabled ? 16777215 : 10526880;
        String msg = this.displayString;
        if (!msg.isEmpty()) {
            int textWidth = mc.fontRenderer.getStringWidth(msg);
            int textX = this.x + (this.width - textWidth) / 2;
            int textY = this.y + (this.height - 8) / 2;
            mc.fontRenderer.drawString(msg, textX, textY, color);
        }
    }

    /**
     * 9-slice border drawing for slider textures.
     * Replaces the 1.20.1 blitWithBorder method.
     */
    protected static void drawScaledBorder(int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int topBorder, int bottomBorder, int leftBorder, int rightBorder) {
        int fillerWidth = textureWidth - leftBorder - rightBorder;
        int fillerHeight = textureHeight - topBorder - bottomBorder;
        int canvasWidth = width - leftBorder - rightBorder;
        int canvasHeight = height - topBorder - bottomBorder;
        int xPasses = canvasWidth / fillerWidth;
        int remainderWidth = canvasWidth % fillerWidth;
        int yPasses = canvasHeight / fillerHeight;
        int remainderHeight = canvasHeight % fillerHeight;

        // Corners
        drawTexturedRect(x, y, u, v, leftBorder, topBorder);
        drawTexturedRect(x + leftBorder + canvasWidth, y, u + leftBorder + fillerWidth, v, rightBorder, topBorder);
        drawTexturedRect(x, y + topBorder + canvasHeight, u, v + topBorder + fillerHeight, leftBorder, bottomBorder);
        drawTexturedRect(x + leftBorder + canvasWidth, y + topBorder + canvasHeight, u + leftBorder + fillerWidth, v + topBorder + fillerHeight, rightBorder, bottomBorder);

        // Top/bottom edges
        for (int i = 0; i < xPasses + (remainderWidth > 0 ? 1 : 0); i++) {
            int drawWidth = (i == xPasses ? remainderWidth : fillerWidth);
            drawTexturedRect(x + leftBorder + (i * fillerWidth), y, u + leftBorder, v, drawWidth, topBorder);
            drawTexturedRect(x + leftBorder + (i * fillerWidth), y + topBorder + canvasHeight, u + leftBorder, v + topBorder + fillerHeight, drawWidth, bottomBorder);

            // Center fill
            for (int j = 0; j < yPasses + (remainderHeight > 0 ? 1 : 0); j++) {
                int drawHeight = (j == yPasses ? remainderHeight : fillerHeight);
                drawTexturedRect(x + leftBorder + (i * fillerWidth), y + topBorder + (j * fillerHeight), u + leftBorder, v + topBorder, drawWidth, drawHeight);
            }
        }

        // Left/right edges
        for (int j = 0; j < yPasses + (remainderHeight > 0 ? 1 : 0); j++) {
            int drawHeight = (j == yPasses ? remainderHeight : fillerHeight);
            drawTexturedRect(x, y + topBorder + (j * fillerHeight), u, v + topBorder, leftBorder, drawHeight);
            drawTexturedRect(x + leftBorder + canvasWidth, y + topBorder + (j * fillerHeight), u + leftBorder + fillerWidth, v + topBorder, rightBorder, drawHeight);
        }
    }

    private static void drawTexturedRect(int x, int y, int u, int v, int width, int height) {
        float f = 1.0f / 256.0f;
        Gui.drawModalRectWithCustomSizedTexture(x, y, u, v, width, height, 256, 256);
    }
}
