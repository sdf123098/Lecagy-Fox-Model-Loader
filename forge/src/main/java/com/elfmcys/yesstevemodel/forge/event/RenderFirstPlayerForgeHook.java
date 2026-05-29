package com.elfmcys.yesstevemodel.forge.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.event.RenderFirstPlayerBackground;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID, value = Side.CLIENT)
@SideOnly(Side.CLIENT)
public final class RenderFirstPlayerForgeHook {

    private RenderFirstPlayerForgeHook() {
    }

    // 1.12.2 没有 RenderLevelStageEvent，使用 RenderWorldLastEvent 代替
    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        RenderFirstPlayerBackground.resetFrame();
    }

    // 1.12.2 的 RenderHandEvent API 不同，需要适配
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        // 1.12.2 的 RenderHandEvent 没有 PoseStack 和 MultiBufferSource
        // 需要使用不同的 API
        // RenderFirstPlayerBackground.onRenderHand(...);
    }
}
