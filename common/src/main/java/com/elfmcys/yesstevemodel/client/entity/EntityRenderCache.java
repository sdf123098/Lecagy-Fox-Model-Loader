package com.elfmcys.yesstevemodel.client.entity;

import com.elfmcys.yesstevemodel.config.GeneralConfig;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;

import java.lang.ref.WeakReference;

public class EntityRenderCache {

    private static final ReferenceArrayList<WeakReference<GeoEntity<?>>> weakRefs = new ReferenceArrayList<>(64);

    private static final ReferenceArrayList<GeoEntity<?>> strongRefs = new ReferenceArrayList<>(16);

    public static void register(GeoEntity<?> entity) {
        weakRefs.add(new WeakReference<>(entity));
    }

    public static void tick(float partialTick) {
        if (Minecraft.getMinecraft().player == null) {
            return;
        }
        ObjectListIterator<WeakReference<GeoEntity<?>>> it = weakRefs.iterator();
        while (it.hasNext()) {
            GeoEntity geoEntity = (GeoEntity) ((WeakReference<?>) it.next()).get();
            if (geoEntity == null) {
                it.remove();
            } else if (!geoEntity.isDebugMode()) {
                it.remove();
            } else {
                geoEntity.tickModel();
                if (geoEntity.supportsAsync() && geoEntity.isModelInitialized() && geoEntity.isModelReady()) {
                    Entity entity = geoEntity.getEntity();
                    if (entity instanceof AbstractClientPlayer) {
                        if (entity instanceof EntityPlayerSP) {
                            if (!GeneralConfig.DISABLE_SELF_MODEL) {
                                geoEntity.submitAsyncUpdate(partialTick);
                                strongRefs.add(geoEntity);
                            }
                        } else if (!GeneralConfig.DISABLE_OTHER_MODEL) {
                            geoEntity.submitAsyncUpdate(partialTick);
                            strongRefs.add(geoEntity);
                        }
                    } else if (entity instanceof net.minecraft.entity.projectile.EntityThrowable || entity instanceof net.minecraft.entity.projectile.EntityArrow) {
                        if (!GeneralConfig.DISABLE_PROJECTILE_MODEL) {
                            geoEntity.submitAsyncUpdate(partialTick);
                            strongRefs.add(geoEntity);
                        }
                    } else if (!GeneralConfig.DISABLE_VEHICLE_MODEL) {
                        geoEntity.submitAsyncUpdate(partialTick);
                        strongRefs.add(geoEntity);
                    }
                }
            }
        }
    }

    public static void clear() {
        ObjectListIterator<GeoEntity<?>> it = strongRefs.iterator();
        while (it.hasNext()) {
            try {
                it.next().awaitAsyncResult();
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
        strongRefs.clear();
    }
}