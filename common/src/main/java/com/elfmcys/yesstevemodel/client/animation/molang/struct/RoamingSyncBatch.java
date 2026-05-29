package com.elfmcys.yesstevemodel.client.animation.molang.struct;

import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;

import java.util.Objects;

public final class RoamingSyncBatch {
    private final int modelHashId;
    private final Int2FloatOpenHashMap changedVariables;

    public RoamingSyncBatch(int modelHashId, Int2FloatOpenHashMap changedVariables) {
        this.modelHashId = modelHashId;
        this.changedVariables = changedVariables;
    }

    public RoamingSyncBatch(int modelHashId, int initialCapacity) {
        this(modelHashId, new Int2FloatOpenHashMap(initialCapacity));
    }

    public int modelHashId() { return this.modelHashId; }
    public Int2FloatOpenHashMap changedVariables() { return this.changedVariables; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RoamingSyncBatch)) return false;
        RoamingSyncBatch that = (RoamingSyncBatch) o;
        return this.modelHashId == that.modelHashId && Objects.equals(this.changedVariables, that.changedVariables);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelHashId, changedVariables);
    }

    @Override
    public String toString() {
        return "RoamingSyncBatch[modelHashId=" + modelHashId + ", changedVariables=" + changedVariables + "]";
    }
}