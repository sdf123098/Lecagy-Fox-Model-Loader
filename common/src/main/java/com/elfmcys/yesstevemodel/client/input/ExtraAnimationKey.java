package com.elfmcys.yesstevemodel.client.input;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.event.AnimationLockEvent;
import com.elfmcys.yesstevemodel.client.gui.AnimationRouletteScreen;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SPlayAnimationPacket;
import com.elfmcys.yesstevemodel.resource.models.ModelProperties;
import com.elfmcys.yesstevemodel.util.InputUtil;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import com.google.common.collect.Lists;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;

import org.lwjgl.input.Keyboard;

import java.util.List;

public final class ExtraAnimationKey {

    public static final List<KeyBinding> KEY_BINDINGS = Lists.newArrayList();

    private static boolean initialized = false;

    private ExtraAnimationKey() {
    }

    public static List<KeyBinding> getKeyBindings() {
        if (!initialized) {
            initialized = true;
            if (YesSteveModel.isAvailable()) {
                for (int i = 0; i <= 7; i++) {
                    KeyBinding binding = new KeyBinding(
                            String.format("key.yes_steve_model.extra_animation.%d.desc", Integer.valueOf(i)),
                            Keyboard.KEY_NONE,
                            "key.category.yes_steve_model"
                    );
                    KEY_BINDINGS.add(binding);
                }
            }
        }
        return KEY_BINDINGS;
    }

    public static void register() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return;
        }
        for (KeyBinding binding : getKeyBindings()) {
            ClientRegistry.registerKeyBinding(binding);
        }
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    private static class Handler {
        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event) {
            if (!YesSteveModel.isAvailable() || !InputUtil.isPlayerReady()) {
                return;
            }
            EntityPlayerSP player = Minecraft.getMinecraft().player;
            for (KeyBinding binding : KEY_BINDINGS) {
                if (binding.isPressed() && player != null && !AnimationLockEvent.isPlayerMoving(player)) {
                    PlayerCapability.get(player).ifPresent(cap -> {
                        ModelAssembly modelAssembly = cap.getModelAssembly();
                        int index = KEY_BINDINGS.indexOf(binding);
                        ModelProperties modelProperties = modelAssembly.getModelData().getModelProperties();
                        OrderedStringMap<String, String> map = modelProperties.getExtraAnimation();
                        if (map.size() > index) {
                            String rouletteKey = map.getKeyAt(index);
                            if ("#return".equals(rouletteKey)) {
                                NetworkHandler.sendToServer(C2SPlayAnimationPacket.createDefault());
                                return;
                            }
                            if (rouletteKey.startsWith("#") && modelProperties.getExtraAnimationClassify().containsKey(rouletteKey.substring(1))) {
                                AnimationRouletteScreen.setInitialSubmenu(rouletteKey.substring(1));
                                Minecraft.getMinecraft().displayGuiScreen(new AnimationRouletteScreen(modelProperties.getExtraAnimationButtons(), modelProperties.getExtraAnimationClassify(), modelAssembly, cap));
                                return;
                            }
                            NetworkHandler.sendToServer(new C2SPlayAnimationPacket(index, StringPool.EMPTY));
                        }
                    });
                    return;
                }
            }
        }
    }
}