package com.elfmcys.yesstevemodel.audio;

import com.elfmcys.yesstevemodel.config.GeneralConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.Entity;

import java.util.Random;

public class YSMTickableSoundInstance extends PositionedSound implements ITickableSound, IAudioPlayer {

    public final Entity entity;
    public float targetVolume;
    private boolean donePlaying = false;

    public YSMTickableSoundInstance(SoundEvent soundEvent, Entity entity) {
        super(new ResourceLocation(soundEvent.getSoundName().toString()), SoundCategory.PLAYERS);
        this.targetVolume = 1.0f;
        this.entity = entity;
        this.xPosF = (float) this.entity.posX;
        this.yPosF = (float) this.entity.posY;
        this.zPosF = (float) this.entity.posZ;
        this.repeat = false;
        this.volume = 1.0f;
        this.pitch = 1.0f;
    }

    @Override
    public void update() {
        this.volume = (this.targetVolume * (float) GeneralConfig.SOUND_VOLUME) / 100.0f;
        if (this.entity.isDead) {
            this.donePlaying = true;
            return;
        }
        this.xPosF = (float) this.entity.posX;
        this.yPosF = (float) this.entity.posY;
        this.zPosF = (float) this.entity.posZ;
    }

    @Override
    public boolean isStopped() {
        return this.donePlaying;
    }

    @Override
    public boolean isDonePlaying() {
        return this.donePlaying;
    }

    public void setVolume(float f) {
        this.targetVolume = f;
    }

    public void setPitch(float f) {
        this.pitch = f;
    }

    public void stopSound() {
        this.attenuationType = AttenuationType.NONE;
        this.repeat = false;
    }

    @Override
    public void release() {
        this.donePlaying = true;
        Minecraft.getMinecraft().getSoundHandler().stopSound(this);
    }

    public void setLooping(boolean z) {
        this.repeat = z;
    }
}
