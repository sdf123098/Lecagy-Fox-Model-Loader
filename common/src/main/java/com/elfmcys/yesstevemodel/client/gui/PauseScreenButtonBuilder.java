package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class PauseScreenButtonBuilder {
    private static final int SKIN_BUTTON_ID = 100;
    private static final int EXTRA_BUTTON_ID = 101;
    private static final int ROULETTE_BUTTON_ID = 102;

    public static boolean isServerConnected() {
        return YesSteveModel.isOnAndroid();
    }

    @Nullable
    public static List<GuiButton> createButtons(GuiIngameMenu pauseScreen) {
        if (isServerConnected()) {
            Minecraft minecraft = Minecraft.getMinecraft();
            GuiButton skinButton = new GuiButton(SKIN_BUTTON_ID,
                    (pauseScreen.width / 2) - 69, pauseScreen.height - 35, 138, 20,
                    new TextComponentTranslation("gui.yes_steve_model.skin").getFormattedText());
            GuiButton extraButton = new GuiButton(EXTRA_BUTTON_ID,
                    (pauseScreen.width / 2) - 120, pauseScreen.height - 35, 50, 20,
                    "⚙");
            GuiButton rouletteButton = new GuiButton(ROULETTE_BUTTON_ID,
                    (pauseScreen.width / 2) + 69, pauseScreen.height - 35, 50, 20,
                    "😄");
            return Arrays.asList(skinButton, extraButton, rouletteButton);
        }
        return null;
    }

    public static void handleButtonClick(GuiButton button, GuiScreen parentScreen) {
        Minecraft minecraft = Minecraft.getMinecraft();
        switch (button.id) {
            case SKIN_BUTTON_ID:
                minecraft.displayGuiScreen(new PlayerModelScreen());
                break;
            case EXTRA_BUTTON_ID:
                minecraft.displayGuiScreen(new ExtraPlayerRenderScreen());
                break;
            case ROULETTE_BUTTON_ID:
                if (minecraft.player != null) {
                    PlayerCapability.get(minecraft.player).ifPresent(cap -> {
                        String str = cap.getModelId();
                        ModelAssembly modelAssembly = cap.getModelAssembly();
                        if (modelAssembly != null && !modelAssembly.getModelData().getModelProperties().getExtraAnimation().isEmpty()) {
                            minecraft.displayGuiScreen(new AnimationRouletteScreen(str, modelAssembly, cap));
                        }
                    });
                }
                break;
        }
    }
}
