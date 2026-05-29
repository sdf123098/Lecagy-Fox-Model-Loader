package com.elfmcys.yesstevemodel.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;

import java.io.IOException;

public class DownloadScreen extends GuiScreen {

    private static final int RETURN_BUTTON_ID = 0;

    private final PlayerModelScreen parentScreen;

    private int guiLeft;

    private int guiTop;

    public DownloadScreen(PlayerModelScreen modelScreen) {
        this.parentScreen = modelScreen;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.guiLeft = (this.width - 420) / 2;
        this.guiTop = (this.height - 235) / 2;
        this.buttonList.add(new GuiButton(RETURN_BUTTON_ID, this.guiLeft + 5, this.guiTop, 80, 18, I18n.format("gui.yes_steve_model.model.return")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == RETURN_BUTTON_ID) {
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Coming Soooooooooooooooooooooooooon™", this.width / 2, (this.height / 2) - 5, 0xAA0000); // DARK_RED
        super.drawScreen(mouseX, mouseY, partialTick);
    }
}
