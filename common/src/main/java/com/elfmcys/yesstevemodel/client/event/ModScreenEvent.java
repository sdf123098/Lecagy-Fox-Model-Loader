package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.client.gui.DownloadScreen;
import com.elfmcys.yesstevemodel.client.gui.PlayerModelScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.jetbrains.annotations.Nullable;

@SideOnly(Side.CLIENT)
public class ModScreenEvent {

    public static final String IMC_METHOD = "DownloadScreen";

    @Nullable
    private static GuiScreen receivedScreen;

    private ModScreenEvent() {
    }

    public static void setReceivedScreen(@Nullable GuiScreen screen) {
        receivedScreen = screen;
    }

    public static void openScreen(PlayerModelScreen modelScreen) {
        GuiScreen screen = receivedScreen != null ? receivedScreen : new DownloadScreen(modelScreen);
        Minecraft.getMinecraft().displayGuiScreen(screen);
    }
}
