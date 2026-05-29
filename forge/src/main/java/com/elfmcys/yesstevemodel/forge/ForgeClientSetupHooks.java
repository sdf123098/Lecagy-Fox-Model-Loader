package com.elfmcys.yesstevemodel.forge;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.client.compat.curios.CuriosCompat;
import com.elfmcys.yesstevemodel.client.compat.optifine.OptiFineDetector;
import com.elfmcys.yesstevemodel.client.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import com.elfmcys.yesstevemodel.client.renderer.ExtraPlayerOverlay;
import com.elfmcys.yesstevemodel.client.renderer.ModelSyncStateOverlay;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID, value = Side.CLIENT)
public final class ForgeClientSetupHooks {

    private static final Logger LOGGER = LogManager.getLogger(YesSteveModel.MOD_ID);

    private ForgeClientSetupHooks() {
    }

    public static void onClientInit(FMLInitializationEvent event) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        LOGGER.info("OpenYSM client initialization");

        // Initialize compatible mod integrations
        CuriosCompat.init();
        OptiFineDetector.init();
        SlashBladeCompat.init();

        // Load default model
        ClientModelManager.loadDefaultModel();
    }

    public static void onClientPostInit(FMLPostInitializationEvent event) {
        // Register HUD overlays
        // AnimationDebugOverlay, ExtraPlayerOverlay, ModelSyncStateOverlay
        // will be registered via RenderGameOverlayEvent in the event system
    }
}
