package com.elfmcys.yesstevemodel.forge.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.event.ModScreenEvent;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInterModComms;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public final class ModScreenForgeHook {

    private ModScreenForgeHook() {
    }

    // 1.12.2 使用 FMLInterModComms 而不是 InterModProcessEvent
    // 暂时桩化，需要在合适的地方处理 IMC 消息
    public static void processIMCMessages() {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        // 1.12.2 的 IMC 处理方式不同，需要适配
    }
}
