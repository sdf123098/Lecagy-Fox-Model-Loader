package com.elfmcys.yesstevemodel.geckolib3.util;

/**
 * A simple int-key + reference-value pair, replacing IntReferenceImmutablePair
 * which doesn't exist in 1.12.2 fastutil.
 */
public final class IntIValuePair<V> {

    private final int key;
    private final V value;

    public IntIValuePair(int key, V value) {
        this.key = key;
        this.value = value;
    }

    public int leftInt() {
        return key;
    }

    public V right() {
        return value;
    }

    public int getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}
