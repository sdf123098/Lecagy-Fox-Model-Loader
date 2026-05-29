package com.elfmcys.yesstevemodel.audio;

// TODO: Needs 1.12.2 adaptation - AudioStream doesn't exist in 1.12.2
// import net.minecraft.client.audio.AudioStream;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.nio.ByteBuffer;

public class AudioStreamWrapper implements IAudioStreamSupport {

    private static final ByteBuffer EMPTY_BUFFER = BufferUtils.createByteBuffer(0);

    private final IAudioStreamFactory streamFactory;

    private final AudioFormat audioFormat;

    // TODO: Needs 1.12.2 adaptation - AudioStream doesn't exist in 1.12.2
    private volatile boolean closed;

    public AudioStreamWrapper(IAudioStreamFactory streamFactory2) throws UnsupportedAudioFileException, IOException {
        this.streamFactory = streamFactory2;
        // TODO: Needs 1.12.2 adaptation - AudioStream doesn't exist in 1.12.2
        this.audioFormat = null;
    }

    @NotNull
    public AudioFormat getFormat() {
        return this.audioFormat;
    }

    @NotNull
    public ByteBuffer read(int i) throws IOException {
        // TODO: Needs 1.12.2 adaptation - AudioStream doesn't exist in 1.12.2
        return EMPTY_BUFFER;
    }

    public void close() throws IOException {
        this.closed = true;
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }
}