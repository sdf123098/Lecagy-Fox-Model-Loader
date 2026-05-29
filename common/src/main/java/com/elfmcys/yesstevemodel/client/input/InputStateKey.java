package com.elfmcys.yesstevemodel.client.input;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.util.InputUtil;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class InputStateKey {

    public static volatile boolean[] keyStates = new boolean[349];

    public static volatile boolean[] mouseStates = new boolean[8];

    private InputStateKey() {
    }

    public static void register() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return;
        }
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    private static class Handler {
        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event) {
            if (YesSteveModel.isAvailable() && InputUtil.isPlayerReady()) {
                int keyCode = Keyboard.getEventKey();
                boolean keyState = Keyboard.getEventKeyState();
                if (32 <= keyCode && keyCode <= 348) {
                    keyStates[keyCode] = keyState;
                }
            }
        }

        @SubscribeEvent
        public void onMouseInput(InputEvent.MouseInputEvent event) {
            if (YesSteveModel.isAvailable() && InputUtil.isPlayerReady()) {
                int button = Mouse.getEventButton();
                boolean buttonState = Mouse.getEventButtonState();
                if (0 <= button && button <= 7) {
                    mouseStates[button] = buttonState;
                }
            }
        }
    }
}
