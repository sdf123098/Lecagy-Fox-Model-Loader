package com.elfmcys.yesstevemodel.client.input;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.gui.ExtraPlayerConfigScreen;
import com.elfmcys.yesstevemodel.client.gui.PlayerModelScreen;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.util.InputUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;

import org.lwjgl.input.Keyboard;

public final class PlayerModelToggleKey {

    public static final KeyBinding KEY_BINDING = new KeyBinding(
            "key.yes_steve_model.player_model.desc",
            Keyboard.KEY_Y,
            "key.category.yes_steve_model"
    );

    private PlayerModelToggleKey() {
    }

    public static void register() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return;
        }
        ClientRegistry.registerKeyBinding(KEY_BINDING);
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    private static class Handler {
        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event) {
            if (InputUtil.isPlayerReady() && KEY_BINDING.isPressed()) {
                if (!YesSteveModel.isAvailable()) {
                    // 1.12.2 sendUnavailableMessage not implemented
                    return;
                }
                if (NetworkHandler.isClientConnected() && !ServerConfig.CAN_SWITCH_MODEL) {
                    Minecraft.getMinecraft().displayGuiScreen(new ExtraPlayerConfigScreen(null));
                } else {
                    Minecraft.getMinecraft().displayGuiScreen(new PlayerModelScreen());
                }
            }
        }
    }
}