package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import java.awt.Desktop;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

public class OpenModelFolderScreen extends GuiScreen {

    private static final int OPEN_FOLDER_ID = 0;
    private static final int RETURN_ID = 1;

    private final PlayerModelScreen parentScreen;

    public OpenModelFolderScreen(PlayerModelScreen modelScreen) {
        this.parentScreen = modelScreen;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        int x = (this.width - 310) / 2;
        int y = (this.height / 2) + 60;
        this.buttonList.add(new GuiButton(OPEN_FOLDER_ID, x, y, 150, 20, I18n.format("gui.yes_steve_model.open_model_folder.open")));
        this.buttonList.add(new GuiButton(RETURN_ID, x + 160, y, 150, 20, I18n.format("gui.yes_steve_model.model.return")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == OPEN_FOLDER_ID) {
            Desktop.getDesktop().open(ServerModelManager.CUSTOM.toFile());
        } else if (button.id == RETURN_ID) {
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        this.fontRenderer.drawSplitString(I18n.format("gui.yes_steve_model.open_model_folder.tips"), (this.width - 400) / 2, (this.height / 2) - 80, 400, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTick);
    }
}
