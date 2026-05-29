package com.elfmcys.yesstevemodel.util;

/**
 * A functional interface that takes three arguments and returns a result.
 * Replacement for org.apache.commons.lang3.function.TriFunction which is not available in 1.12.2.
 */
@FunctionalInterface
public interface TriFunction<A, B, C, R> {
    R apply(A a, B b, C c);
}
