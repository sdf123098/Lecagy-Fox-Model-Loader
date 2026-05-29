package com.elfmcys.yesstevemodel.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.Entity;
import org.jetbrains.annotations.NotNull;

// 1.12.2 版本 - 音频流功能需要简化
public class YSMSoundInstance extends YSMTickableSoundInstance {

    private final IAudioStreamFactory streamFactory;

    private volatile IAudioStreamSupport audioStream;

    public YSMSoundInstance(SoundEvent soundEvent, IAudioStreamFactory streamFactory2, Entity entity) {
        super(soundEvent, entity);
        this.streamFactory = streamFactory2;
    }

    @Override
    public boolean isDonePlaying() {
        if (this.audioStream == null) {
            return super.isDonePlaying();
        }
        if (this.audioStream.isClosed()) {
            if (!super.isDonePlaying()) {
                super.release();
                return true;
            }
            return true;
        }
        return super.isDonePlaying();
    }
}
