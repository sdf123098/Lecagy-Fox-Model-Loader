package com.elfmcys.yesstevemodel.model.format;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import net.minecraft.util.text.ITextComponent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class UUIDComponentData {

    private final boolean isEnabled;

    @Nullable
    private final ITextComponent displayComponent;

    private final Set<UUID> uuidSet;

    @Nullable
    private final Map<UUID, ITextComponent> uuidComponentMap;

    public UUIDComponentData(boolean isEnabled, @Nullable Object obj, UUID[] uuidArr, @Nullable Map<UUID, Object> map) {
        this.isEnabled = isEnabled;
        this.displayComponent = (ITextComponent) obj;
        this.uuidSet = ImmutableSet.copyOf(uuidArr);
        this.uuidComponentMap = map == null ? null : (Map<UUID, ITextComponent>) ImmutableMap.copyOf((Map<?, ?>) map);
    }

    public boolean isEnabled() {
        return this.isEnabled;
    }

    @Nullable
    public ITextComponent getDisplayComponent() {
        return this.displayComponent;
    }

    public Set<UUID> getUuidSet() {
        return this.uuidSet;
    }

    @Nullable
    public Map<UUID, ITextComponent> getUuidComponentMap() {
        return this.uuidComponentMap;
    }
}
