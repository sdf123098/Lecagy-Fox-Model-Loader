package com.elfmcys.yesstevemodel.audio;

import com.elfmcys.yesstevemodel.ResourceCleanupHelper;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import net.minecraft.client.renderer.GlStateManager;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.Minecraft;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class AudioStreamCache {

    private static final IdentityHashMap<ModelAssembly, WeakReference<CachedAudioStreamProvider>> providerCache = new IdentityHashMap<>();

    private static final Object LOCK = new Object();

    public static IAudioStreamProvider getOrCreateProvider(ModelAssembly renderContext) {
        CachedAudioStreamProvider existingProvider;
        // 1.12.2 没有 RenderSystem.assertOnRenderThread()
        // 可以添加自己的线程检查逻辑
        synchronized (LOCK) {
            WeakReference<CachedAudioStreamProvider> weakReference = providerCache.get(renderContext);
            if (weakReference != null && (existingProvider = weakReference.get()) != null) {
                return existingProvider;
            }
            CachedAudioStreamProvider newProvider = new CachedAudioStreamProvider();
            ResourceCleanupHelper.registerCleanup(newProvider, renderContext, it -> {
                // 1.12.2 没有 execute() 方法，直接在当前线程移除
                synchronized (LOCK) {
                    providerCache.remove(it);
                }
            });
            providerCache.put(renderContext, new WeakReference<>(newProvider));
            return newProvider;
        }
    }

    public static class CachedAudioStreamProvider implements IAudioStreamProvider {

        private final ConcurrentHashMap<AudioTrackData, CachedAudioEntry> cachedEntries = new ConcurrentHashMap<>();

        private final ConcurrentHashMap<AudioTrackData, Object> pendingTracks = new ConcurrentHashMap<>();

        CachedAudioStreamProvider() {
        }

        public void cacheAudioData(AudioTrackData trackData, ByteBuffer byteBuffer, IntArrayList intArrayList) {
            this.cachedEntries.put(trackData, new CachedAudioEntry(byteBuffer, new AudioFormat(trackData.getSampleRate(), 16, 1, true, false), intArrayList));
            this.pendingTracks.remove(trackData);
        }

        @Override
        public IAudioStreamSupport createAudioStream(AudioTrackData trackData) throws UnsupportedAudioFileException, IOException {
            AudioCacheBuilder cacheBuilder;
            CachedAudioEntry audioEntry = this.cachedEntries.get(trackData);
            if (audioEntry != null) {
                return new SeekableAudioStream(audioEntry.audioData.duplicate(), audioEntry.seekPositions, audioEntry.audioFormat);
            }
            if (trackData.getDuration() / trackData.getSampleRate() <= 4 && !this.pendingTracks.contains(trackData)) {
                cacheBuilder = new AudioCacheBuilder(this, trackData);
                this.pendingTracks.put(trackData, AudioStreamCache.LOCK);
            } else {
                cacheBuilder = null;
            }
            IAudioStreamSupport result = null;
            switch (trackData.getCodec()) {
                case VORBIS: result = new OggVorbisAudioStream(trackData.getData(), cacheBuilder); break;
                case OPUS: result = new OggOpusAudioStream(trackData.getData(), cacheBuilder); break;
                default: throw new UnsupportedAudioFileException();
            }
            return result;
        }

        private static final class CachedAudioEntry {
            private final ByteBuffer audioData;
            private final AudioFormat audioFormat;
            private final IntArrayList seekPositions;

            CachedAudioEntry(ByteBuffer audioData, AudioFormat audioFormat, IntArrayList seekPositions) {
                this.audioData = audioData;
                this.audioFormat = audioFormat;
                this.seekPositions = seekPositions;
            }

            public ByteBuffer audioData() { return this.audioData; }
            public AudioFormat audioFormat() { return this.audioFormat; }
            public IntArrayList seekPositions() { return this.seekPositions; }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof CachedAudioEntry)) return false;
                CachedAudioEntry that = (CachedAudioEntry) o;
                return Objects.equals(this.audioData, that.audioData) && Objects.equals(this.audioFormat, that.audioFormat) && Objects.equals(this.seekPositions, that.seekPositions);
            }

            @Override
            public int hashCode() {
                return Objects.hash(audioData, audioFormat, seekPositions);
            }

            @Override
            public String toString() {
                return "CachedAudioEntry[audioData=" + audioData + ", audioFormat=" + audioFormat + ", seekPositions=" + seekPositions + "]";
            }
        }
    }
}