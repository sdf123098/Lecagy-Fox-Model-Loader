package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class EntityJoinCallbackEvent {

    private static final Cache<Integer, List<Consumer<Entity>>> callbackCache = CacheBuilder.newBuilder().expireAfterAccess(30, TimeUnit.SECONDS).build();

    private EntityJoinCallbackEvent() {
    }

    public static void register() {
        if ((FMLCommonHandler.instance().getSide() == Side.SERVER)) {
            return;
        }
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    private static class Handler {
        @SubscribeEvent
        public void onEntityJoin(EntityJoinWorldEvent event) {
            Entity entity = event.getEntity();
            net.minecraft.world.World world = event.getWorld();
            if (!YesSteveModel.isAvailable() || world == null || !world.isRemote) {
                return;
            }
            List<Consumer<Entity>> list = callbackCache.getIfPresent(entity.getEntityId());
            if (list != null) {
                for (Consumer<Entity> entityConsumer : list) {
                    entityConsumer.accept(entity);
                }
            }
            callbackCache.invalidate(entity.getEntityId());
        }
    }

    public static void addCallback(int entityId, Consumer<Entity> consumer) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            WorldClient clientWorld = Minecraft.getMinecraft().world;
            if (clientWorld != null) {
                Entity entity = clientWorld.getEntityByID(entityId);
                if (entity != null) {
                    consumer.accept(entity);
                } else {
                    addToCallbackList(entityId, consumer);
                }
            } else {
                addToCallbackList(entityId, consumer);
            }
        });
    }

    private static void addToCallbackList(int entityId, Consumer<Entity> consumer) {
        List<Consumer<Entity>> arrayList = callbackCache.getIfPresent(entityId);
        if (arrayList == null) {
            arrayList = new ArrayList<>(3);
            callbackCache.put(entityId, arrayList);
        }
        arrayList.add(consumer);
    }
}
