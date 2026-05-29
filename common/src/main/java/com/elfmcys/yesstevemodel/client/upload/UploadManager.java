package com.elfmcys.yesstevemodel.client.upload;

import com.elfmcys.yesstevemodel.ResourceCleanupHelper;
import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.texture.ITextureMap;
import com.google.common.collect.Queues;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.MutablePair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.time.StopWatch;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UploadManager {

    private static final int UPLOAD_TIME_LIMIT_MS = 20;

    private static long textureCounter = 0;

    private static final IdentityHashMap<AbstractTexture, WeakReference<TextureLocatable>> textureCache = new IdentityHashMap<>();

    private static final Queue<Pair<TextureLocatable, AbstractTexture>> pendingUploads = Queues.newArrayDeque();

    private static final ConcurrentHashMap<AbstractTexture, MutablePair<ResourceLocation, Integer>> expiredTextures = new ConcurrentHashMap<>();

    private static final Queue<ResourceLocation> pendingReleases = Queues.newArrayDeque();

    public static IResourceLocatable getOrCreateLocatable(AbstractTexture texture, boolean register) {
        return getOrCreateLocatableWithSize(texture, register, 200);
    }

    public static IResourceLocatable getOrCreateLocatableWithSize(AbstractTexture texture, boolean register, int sizeHint) {
        // 1.12.2 没有 RenderSystem.assertOnRenderThread()
        WeakReference<TextureLocatable> weakReference = textureCache.get(texture);
        if (weakReference != null) {
            TextureLocatable locatable = weakReference.get();
            if (locatable != null) {
                if (register && !locatable.registered) {
                    registerTexture(texture, locatable);
                }
                return locatable;
            }
            textureCache.remove(texture);
        }
        MutablePair<ResourceLocation, Integer> removed = expiredTextures.remove(texture);
        TextureLocatable locatable;
        if (removed != null) {
            locatable = new TextureLocatable(removed.getLeft(), sizeHint);
        } else {
            locatable = new TextureLocatable(sizeHint);
        }
        if (texture instanceof ITextureMap) {
            for (AbstractTexture suffixTexture : ((ITextureMap) texture).getSuffixTextures().values()) {
                if (locatable.suffixTextures == null)
                    locatable.suffixTextures = new ArrayList<>(2);

                locatable.suffixTextures.add(getOrCreateLocatableWithSize(suffixTexture, register, sizeHint));
            }
        }
        textureCache.put(texture, new WeakReference<>(locatable));
        if (register) {
            registerTexture(texture, locatable);
        } else {
            pendingUploads.add(Pair.of(locatable, texture));
        }
        return locatable;
    }

    public static void removeTexture(AbstractTexture abstractTexture) {
        // 1.12.2 没有 RenderSystem.assertOnRenderThread()
        textureCache.remove(abstractTexture);
    }

    public static void processPendingUploads() {
        // 1.12.2 没有 RenderSystem.assertOnRenderThread()
        if (!expiredTextures.isEmpty()) {
            Iterator<Map.Entry<AbstractTexture, MutablePair<ResourceLocation, Integer>>> it = expiredTextures.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<AbstractTexture, MutablePair<ResourceLocation, Integer>> next = it.next();
                int iSecondInt = next.getValue().getRight();
                if (iSecondInt <= 0) {
                    pendingReleases.add(next.getValue().getLeft());
                    it.remove();
                } else {
                    next.getValue().setRight(iSecondInt - 1);
                }
            }
        }
        StopWatch stopWatchCreateStarted = new StopWatch();
        stopWatchCreateStarted.start();
        do {
            Pair<TextureLocatable, AbstractTexture> pairPoll = pendingUploads.poll();
            if (pairPoll != null) {
                registerTexture(pairPoll.getRight(), pairPoll.getLeft());
            } else {
                TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
                do {
                    ResourceLocation resourceLocationPoll = pendingReleases.poll();
                    if (resourceLocationPoll != null) {
                        textureManager.deleteTexture(resourceLocationPoll);
                    } else {
                        return;
                    }
                } while (stopWatchCreateStarted.getTime() < UPLOAD_TIME_LIMIT_MS);
                return;
            }
        } while (stopWatchCreateStarted.getTime() < UPLOAD_TIME_LIMIT_MS);
    }

    private static void registerTexture(AbstractTexture texture, TextureLocatable locatable) {
        if (!locatable.registered) {
            Minecraft.getMinecraft().getTextureManager().loadTexture(locatable.resourceLocation, texture);
            ResourceCleanupHelper.registerCleanup(locatable, locatable.resourceLocation, resourceLocation -> {
                expiredTextures.put(texture, MutablePair.of(resourceLocation, locatable.resolution));
            });
            locatable.markRegistered();
        }
    }

    private static class TextureLocatable implements IResourceLocatable {

        private final ResourceLocation resourceLocation;

        private final int resolution;

        private List<IResourceLocatable> suffixTextures;

        private volatile boolean registered;

        public TextureLocatable(ResourceLocation resourceLocation, int resolution) {
            this.resourceLocation = resourceLocation;
            this.resolution = resolution;
        }

        TextureLocatable(int resolution) {
            this.resourceLocation = new ResourceLocation(YesSteveModel.MOD_ID, "textures/" + ++textureCounter);
            this.resolution = resolution;
            this.registered = false;
        }

        @Override
        public Optional<ResourceLocation> getResourceLocation() {
            return this.registered ? Optional.of(this.resourceLocation) : Optional.empty();
        }

        public void markRegistered() {
            this.registered = true;
        }
    }
}