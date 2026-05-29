package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.client.event.AnimationLockEvent;
import com.elfmcys.yesstevemodel.client.event.ClientPlayerCloneEvent;
import com.elfmcys.yesstevemodel.client.event.ClientPlayerJoinNotification;
import com.elfmcys.yesstevemodel.client.event.ClientSetupEvent;
import com.elfmcys.yesstevemodel.client.event.ClientTickEvent;
import com.elfmcys.yesstevemodel.client.event.PlayerSkinTextureManager;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public final class YsmEventBootstrap {

    private YsmEventBootstrap() {
    }

    public static void register() {
        // ServerStartupEvent, EnterServerEvent, PlayerLogoutEvent, CapabilityEvent,
        // CommandRegistry, ClientTickEvent use @Mod.EventBusSubscriber - auto-registered
        CommonEvent.nativeInit();

        if (!(FMLCommonHandler.instance().getSide() == Side.SERVER)) {
            EntityJoinCallbackEvent.register();

            ClientSetupEvent.register();
            ClientPlayerJoinNotification.register();
            ClientPlayerCloneEvent.register();
            AnimationLockEvent.register();
            PlayerSkinTextureManager.register();
            RendererManager.register();
        }

    }
}
