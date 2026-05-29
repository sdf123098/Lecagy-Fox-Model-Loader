package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.config.LoadingStateConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

public class LoadingStateButton extends GuiButton {

    private static int nextId = 24000;

    public LoadingStateButton(int x, int y) {
        super(nextId++, x, y, 100, 20, "");
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        // Update display string before drawing
        this.displayString = LoadingStateConfig.LOADING_STATE_POSITION.name();
        super.drawButton(mc, mouseX, mouseY, partialTicks);
        if (!this.visible) return;

        FontRenderer font = mc.fontRenderer;
        String label = I18n.format("gui.yes_steve_model.config.loading_state_position");
        font.drawString(label, this.x + 105, this.y + 6, 16777215);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            LoadingStateConfig.Position stateConfig;
            switch (LoadingStateConfig.LOADING_STATE_POSITION) {
                case TOP_LEFT:
                    stateConfig = LoadingStateConfig.Position.TOP_CENTER;
                    break;
                case TOP_CENTER:
                    stateConfig = LoadingStateConfig.Position.TOP_RIGHT;
                    break;
                case TOP_RIGHT:
                    stateConfig = LoadingStateConfig.Position.BOTTOM_RIGHT;
                    break;
                case BOTTOM_RIGHT:
                    stateConfig = LoadingStateConfig.Position.BOTTOM_CENTER;
                    break;
                case BOTTOM_CENTER:
                    stateConfig = LoadingStateConfig.Position.BOTTOM_LEFT;
                    break;
                case BOTTOM_LEFT:
                    stateConfig = LoadingStateConfig.Position.TOP_LEFT;
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }
            LoadingStateConfig.LOADING_STATE_POSITION = stateConfig;
            return true;
        }
        return false;
    }
}
