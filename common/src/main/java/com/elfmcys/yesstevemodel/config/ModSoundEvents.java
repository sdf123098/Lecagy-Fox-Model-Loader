package com.elfmcys.yesstevemodel.config;

import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = YesSteveModel.MOD_ID)
public class ModSoundEvents {

    public static final SoundEvent CUSTOM_SOUND = new SoundEvent(
            new ResourceLocation(YesSteveModel.MOD_ID, "custom")).setRegistryName(
            new ResourceLocation(YesSteveModel.MOD_ID, "custom"));

    @SubscribeEvent
    public static void onRegisterSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(CUSTOM_SOUND);
    }
}
