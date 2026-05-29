package com.elfmcys.yesstevemodel.forge.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.event.ReplacePlayerRenderEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID, value = Side.CLIENT)
@SideOnly(Side.CLIENT)
public final class ReplacePlayerRenderForgeHook {

    private ReplacePlayerRenderForgeHook() {
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        EntityPlayer player = (EntityPlayer) event.getEntity();
        int packedLight = player.world.getCombinedLight(player.getPosition(), 0);
        if (ReplacePlayerRenderEvent.onRenderPlayerPre(player, event.getPartialRenderTick(), packedLight, event.getX(), event.getY(), event.getZ())) {
            event.setCanceled(true);
        }
    }
}
