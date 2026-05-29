package com.elfmcys.yesstevemodel.audio;

import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// TODO: OggAudioStream is a 1.12.2 class - needs to be implemented or replaced
// This entire class needs to be rewritten for 1.12.2 audio system
public class OggVorbisAudioStream implements IAudioStreamSupport {

    private static final ByteBuffer EMPTY_BUFFER = BufferUtils.createByteBuffer(0);

    // TODO: Replace with 1.12.2 audio implementation
    // private final OggAudioStream oggStream;

    private final AudioFormat audioFormat;

    @Nullable
    private final AudioCacheBuilder cacheBuilder;

    private volatile boolean isClosed;

    private boolean isEndOfStream;

    public OggVorbisAudioStream(ByteBuffer byteBuffer, @Nullable AudioCacheBuilder cacheBuilder) throws UnsupportedAudioFileException, IOException {
        // TODO: Implement with 1.12.2 audio system
        // this.oggStream = new OggAudioStream(new ByteBufInputStream(Unpooled.wrappedBuffer(byteBuffer)));
        // if (this.oggStream.getFormat().getChannels() != 1 && this.oggStream.getFormat().getChannels() != 2) {
        //     throw new UnsupportedAudioFileException();
        // }
        // this.audioFormat = new AudioFormat(this.oggStream.getFormat().getSampleRate(), 16, 1, true, false);
        this.audioFormat = new AudioFormat(44100, 16, 1, true, false); // Default format
        this.cacheBuilder = cacheBuilder;
    }

    @NotNull
    public AudioFormat getFormat() {
        return this.audioFormat;
    }

    @NotNull
    public ByteBuffer read(int i) throws IOException {
        // TODO: Implement with 1.12.2 audio system
        // ByteBuffer byteBufferCreateByteBuffer;
        // if (this.isEndOfStream || this.isClosed) {
        //     return EMPTY_BUFFER;
        // }
        // ByteBuffer byteBufferSlice = this.oggStream.read(this.oggStream.getFormat().getChannels() * i);
        // ...
        return EMPTY_BUFFER;
    }

    public void close() throws IOException {
        if (!this.isClosed) {
            // TODO: Close 1.12.2 audio stream
            // this.oggStream.close();
            this.isClosed = true;
        }
    }

    @Override
    public boolean isClosed() {
        return this.isClosed;
    }
}