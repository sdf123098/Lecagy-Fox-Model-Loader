package com.elfmcys.yesstevemodel.client.input;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.gui.AnimationRouletteScreen;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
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

import rip.ysm.gui.ModernAnimationRouletteScreen;

public final class AnimationRouletteKey {

    public static final KeyBinding KEY_ROULETTE = new KeyBinding(
            "key.yes_steve_model.animation_roulette.desc",
            Keyboard.KEY_Z,
            "key.category.yes_steve_model"
    );

    public static final KeyBinding KEY_LOCK = new KeyBinding(
            "key.yes_steve_model.lock_roulette.desc",
            Keyboard.KEY_L,
            "key.category.yes_steve_model"
    );

    private AnimationRouletteKey() {
    }

    public static void register() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return;
        }
        ClientRegistry.registerKeyBinding(KEY_ROULETTE);
        ClientRegistry.registerKeyBinding(KEY_LOCK);
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    private static class Handler {
        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event) {
            if (YesSteveModel.isAvailable() && InputUtil.isPlayerReady() && KEY_ROULETTE.isPressed()) {
                if (!NetworkHandler.isClientConnected() || ServerConfig.CAN_SWITCH_MODEL) {
                    // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
//                    if (TouhouLittleMaidCompat.isMaidChatAvailable()) {
//                        TouhouLittleMaidCompat.openMaidChat();
//                    } else
                    if (Minecraft.getMinecraft().player != null) {
                        PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                            String modelId = cap.getModelId();
                            ModelAssembly modelAssembly = cap.getModelAssembly();
                            if (modelAssembly != null && !modelAssembly.getModelData().getModelProperties().getExtraAnimation().isEmpty()) {
                                if (Minecraft.getMinecraft().currentScreen == null) {
                                    if (GeneralConfig.effectiveModernRoulette()) {
                                        Minecraft.getMinecraft().displayGuiScreen(new ModernAnimationRouletteScreen(modelId, modelAssembly, cap));
                                    } else {
                                        Minecraft.getMinecraft().displayGuiScreen(new AnimationRouletteScreen(modelId, modelAssembly, cap));
                                    }
                                } else if (Minecraft.getMinecraft().currentScreen instanceof AnimationRouletteScreen || Minecraft.getMinecraft().currentScreen instanceof ModernAnimationRouletteScreen) {
                                    Minecraft.getMinecraft().displayGuiScreen(null);
                                }
                            }
                        });
                    }
                }
            }
        }
    }
}