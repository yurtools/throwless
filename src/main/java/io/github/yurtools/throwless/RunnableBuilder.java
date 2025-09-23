package io.github.yurtools.throwless;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import io.github.yurtools.throwless.Throwing.ThrowingRunnable;

public final class RunnableBuilder extends BaseVoid<RunnableBuilder> {
    private final ThrowingRunnable r;
    private final Map<Class<? extends Throwable>, ThrowingRunnable> alternativeRunnables = new HashMap<>();

    RunnableBuilder(ThrowingRunnable r) { this.r = Objects.requireNonNull(r); }
    @Override protected RunnableBuilder self() { return this; }

    public final <E extends Throwable> RunnableBuilder onExceptionRun(Class<E> exceptionType, ThrowingRunnable alternativeRunnable) {
        Objects.requireNonNull(exceptionType);
        Objects.requireNonNull(alternativeRunnable);
        alternativeRunnables.put(exceptionType, alternativeRunnable);
        return self();
    }

    public Runnable build() { 
        return () -> { 
            try { 
                r.run(); 
            } catch (Throwable e) { 
                // First check if we have an alternative runnable for this exception type
                ThrowingRunnable altRunnable = findBestAlternativeRunnable(e);
                if (altRunnable != null) {
                    try {
                        altRunnable.run();
                    } catch (Throwable altEx) {
                        // If the alternative runnable also throws, handle that exception normally
                        handle(altEx);
                    }
                } else {
                    // No alternative runnable found, use normal exception handling
                    handle(e); 
                }
            } 
        }; 
    }

    public Runnable sneaky() { return build(); }

    private ThrowingRunnable findBestAlternativeRunnable(Throwable e) {
        Class<?> exClass = e.getClass();
        int bestDistance = Integer.MAX_VALUE;
        ThrowingRunnable bestRunnable = null;

        for (Map.Entry<Class<? extends Throwable>, ThrowingRunnable> entry : alternativeRunnables.entrySet()) {
            Class<? extends Throwable> candidateType = entry.getKey();
            if (candidateType.isAssignableFrom(exClass)) {
                int distance = calculateInheritanceDistance(exClass, candidateType);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestRunnable = entry.getValue();
                    if (distance == 0) break; // Exact match
                }
            }
        }

        return bestRunnable;
    }

    private int calculateInheritanceDistance(Class<?> from, Class<?> to) {
        int distance = 0;
        for (Class<?> current = from; current != null; current = current.getSuperclass(), distance++) {
            if (current == to) return distance;
        }
        return Integer.MAX_VALUE;
    }
}
