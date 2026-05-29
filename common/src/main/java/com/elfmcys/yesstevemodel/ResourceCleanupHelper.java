package com.elfmcys.yesstevemodel;

import java.lang.ref.PhantomReference;
import java.lang.ref.ReferenceQueue;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ResourceCleanupHelper {

    private static final ReferenceQueue<Object> REFERENCE_QUEUE = new ReferenceQueue<>();
    private static final Map<PhantomReference<Object>, Runnable> CLEANUP_ACTIONS = new ConcurrentHashMap<>();

    static {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    PhantomReference<?> ref = (PhantomReference<?>) REFERENCE_QUEUE.remove();
                    Runnable action = CLEANUP_ACTIONS.remove(ref);
                    if (action != null) {
                        action.run();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "YSM-Cleanup");
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }

    public static <T> void registerCleanup(Object obj, T t, Consumer<T> consumer) {
        PhantomReference<Object> ref = new PhantomReference<>(obj, REFERENCE_QUEUE);
        CLEANUP_ACTIONS.put(ref, () -> consumer.accept(t));
    }
}
