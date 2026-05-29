package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.animation.AnimationRegister;
import com.elfmcys.yesstevemodel.client.input.AnimationRouletteKey;
import com.elfmcys.yesstevemodel.client.input.DebugAnimationKey;
import com.elfmcys.yesstevemodel.client.input.ExtraAnimationKey;
import com.elfmcys.yesstevemodel.client.input.ExtraPlayerRenderKey;
import com.elfmcys.yesstevemodel.client.input.InputStateKey;
import com.elfmcys.yesstevemodel.client.input.PlayerModelToggleKey;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

@SideOnly(Side.CLIENT)
public final class ClientSetupEvent {

    private ClientSetupEvent() {
    }

    public static void register() {
        registerKeyMappings();
        if (YesSteveModel.isAvailable()) {
            AnimationRegister.registerAnimationState();
        }
    }

    public static void onClientStarted(FMLLoadCompleteEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        checkNativeInitialization();
    }

    private static void registerKeyMappings() {
        PlayerModelToggleKey.register();
        ExtraPlayerRenderKey.register();
        DebugAnimationKey.register();
        AnimationRouletteKey.register();
        InputStateKey.register();
        if (YesSteveModel.isAvailable()) {
            ExtraAnimationKey.register();
        }
    }

    public static Object nativeClientInit() {
        try {
            int maxTexSize = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
            if (maxTexSize <= 0) {
                return new TextComponentString("YSM: OpenGL context not available");
            }
            try {
                int testShader = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
                if (testShader != 0) {
                    GL20.glDeleteShader(testShader);
                }
            } catch (Exception e) {
                return new TextComponentString("YSM: GL20 (shaders) not available");
            }
            return null;
        } catch (Exception e) {
            return new TextComponentString("YSM Client Init Failed: " + e.getMessage());
        }
    }

    private static void checkNativeInitialization() {
        Object result = nativeClientInit();
        if (result != null) {
            String message = "YSM Client Initialization Failed: " + result.toString();
            YesSteveModel.setAvailable(false, message);
            throw new RuntimeException(message);
        }
    }
}
