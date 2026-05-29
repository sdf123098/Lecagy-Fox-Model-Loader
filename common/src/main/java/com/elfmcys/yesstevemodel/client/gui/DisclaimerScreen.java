package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.config.GeneralConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

public class DisclaimerScreen extends GuiScreen {

    private static final int CHECKBOX_ID = 0;
    private static final int CLOSE_BUTTON_ID = 1;

    private boolean checkboxSelected;

    private int textY;

    private int textHeight;

    public DisclaimerScreen() {
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        int size = this.fontRenderer.listFormattedStringToWidth(I18n.format("gui.yes_steve_model.disclaimer.text"), 400).size();
        int i = (size * this.fontRenderer.FONT_HEIGHT) + 20 + 20 + 10 + 20;
        this.textY = (this.width - 400) / 2;
        this.textHeight = (this.height - i) / 2;
        this.checkboxSelected = !GeneralConfig.DISCLAIMER_SHOW;
        String checkboxText = I18n.format("gui.yes_steve_model.disclaimer.read");
        int iWidth = this.fontRenderer.getStringWidth(checkboxText);
        String checkboxLabel = (this.checkboxSelected ? "§a[x] " : "[ ] ") + checkboxText;
        this.buttonList.add(new GuiButton(CHECKBOX_ID, (this.width - iWidth) / 2, (this.textHeight + i) - 50, iWidth, 20, checkboxLabel));
        this.buttonList.add(new GuiButton(CLOSE_BUTTON_ID, (this.width - 300) / 2, (this.textHeight + i) - 20, 300, 20, I18n.format("gui.yes_steve_model.disclaimer.close")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == CHECKBOX_ID) {
            this.checkboxSelected = !this.checkboxSelected;
            String checkboxText = I18n.format("gui.yes_steve_model.disclaimer.read");
            button.displayString = (this.checkboxSelected ? "§a[x] " : "[ ] ") + checkboxText;
        } else if (button.id == CLOSE_BUTTON_ID) {
            if (this.checkboxSelected) {
                GeneralConfig.DISCLAIMER_SHOW = false;
                this.mc.displayGuiScreen(new PlayerModelScreen());
            } else {
                this.mc.displayGuiScreen(null);
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        this.fontRenderer.drawSplitString(I18n.format("gui.yes_steve_model.disclaimer.text"), this.textY, this.textHeight, 400, -1);
        super.drawScreen(mouseX, mouseY, partialTick);
    }
}