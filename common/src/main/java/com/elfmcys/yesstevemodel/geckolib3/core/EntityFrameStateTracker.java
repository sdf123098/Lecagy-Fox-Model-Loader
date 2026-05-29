package com.elfmcys.yesstevemodel.geckolib3.core;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import com.elfmcys.yesstevemodel.geckolib3.util.MathHelper;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class EntityFrameStateTracker<T extends Entity> {

    public T entity;

    private int currentTick;

    private Vec3d lastPosition;

    private String cachedModelId;

    public float currentTime;

    public float timeDelta;

    private Vec3d positionDelta = Vec3d.ZERO;

    private final IntOpenHashSet animatedEntities = new IntOpenHashSet();

    public EntityFrameStateTracker(T entity) {
        this.entity = entity;
    }

    public void reset() {
        this.animatedEntities.clear();
        this.currentTick = 0;
        this.lastPosition = null;
        this.positionDelta = Vec3d.ZERO;
        this.cachedModelId = null;
        this.currentTime = 0.0f;
        this.timeDelta = 0.0f;
    }

    public final void updateState(int tickCount, float seekTime, float frameTime) {
        if (this.currentTick < tickCount) {
            onTickUpdate(tickCount, this.currentTick);
            this.currentTick = tickCount;
        }
        if (this.currentTime < seekTime) {
            onTimeUpdate(seekTime, this.currentTime, frameTime);
            this.currentTime = seekTime;
        }
    }

    public void setEntity(T t) {
        this.entity = t;
    }

    public void onTimeUpdate(float f, float f2, float f3) {
        this.timeDelta = f - f2;
        updatePosition(f3);
        this.cachedModelId = null;
    }

    public void onTickUpdate(int i, int i2) {
        this.animatedEntities.clear();
    }

    private void updatePosition(float f) {
        Vec3d vec3 = new Vec3d(MathHelper.lerp(f, this.entity.prevPosX, this.entity.posX), MathHelper.lerp(f, this.entity.prevPosY, this.entity.posY), MathHelper.lerp(f, this.entity.prevPosZ, this.entity.posZ));
        if (this.lastPosition != null) {
            this.positionDelta = vec3.subtract(this.lastPosition);
        }
        this.lastPosition = vec3;
    }

    public boolean markProcessed(int i) {
        return this.animatedEntities.add(i);
    }

    public boolean isProcessed(int i) {
        return this.animatedEntities.contains(i);
    }

    public Vec3d getPositionDelta() {
        return this.positionDelta;
    }

    @Nullable
    public String getCachedModelId() {
        return this.cachedModelId;
    }

    public void setCachedModelId(String str) {
        this.cachedModelId = str;
    }

    public float getTimeDelta() {
        return this.timeDelta;
    }
}