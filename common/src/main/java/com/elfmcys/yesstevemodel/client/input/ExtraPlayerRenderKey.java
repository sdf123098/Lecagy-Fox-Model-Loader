package com.elfmcys.yesstevemodel.client.input;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.gui.ExtraPlayerRenderScreen;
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

public final class ExtraPlayerRenderKey {

    public static final KeyBinding KEY_BINDING = new KeyBinding(
            "key.yes_steve_model.open_extra_player_render.desc",
            Keyboard.KEY_P,
            "key.category.yes_steve_model"
    );

    private ExtraPlayerRenderKey() {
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
            if (YesSteveModel.isAvailable() && InputUtil.isPlayerReady() && KEY_BINDING.isPressed()) {
                Minecraft.getMinecraft().displayGuiScreen(new ExtraPlayerRenderScreen());
            }
        }
    }
}