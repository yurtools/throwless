package io.github.yurtools.throwless;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import io.github.yurtools.throwless.Throwing.ThrowingConsumer;

public final class ConsumerBuilder<T> extends BaseVoid<ConsumerBuilder<T>> {
    private final ThrowingConsumer<T> c;
    private final Map<Class<? extends Throwable>, ThrowingConsumer<T>> alternativeConsumers = new HashMap<>();

    ConsumerBuilder(ThrowingConsumer<T> c) { this.c = Objects.requireNonNull(c); }
    @Override protected ConsumerBuilder<T> self() { return this; }

    public Consumer<T> build() { 
        return t -> { 
            try { 
                c.accept(t); 
            } catch (Throwable e) { 
                // First check if we have an alternative consumer for this exception type
                ThrowingConsumer<T> altConsumer = findBestAlternativeConsumer(e);
                if (altConsumer != null) {
                    try {
                        altConsumer.accept(t);
                        return;
                    } catch (Throwable altEx) {
                        // If the alternative consumer also throws, handle that exception normally
                        handle(altEx);
                        return;
                    }
                }
                // No alternative consumer found, use normal exception handling
                handle(e); 
            } 
        }; 
    }

    public final <E extends Throwable> ConsumerBuilder<T> onExceptionRun(Class<E> exceptionType, ThrowingConsumer<T> alternativeConsumer) {
        Objects.requireNonNull(exceptionType);
        Objects.requireNonNull(alternativeConsumer);
        alternativeConsumers.put(exceptionType, alternativeConsumer);
        return self();
    }

    public Consumer<T> sneaky() { return build(); }

    private ThrowingConsumer<T> findBestAlternativeConsumer(Throwable e) {
        Class<?> exClass = e.getClass();
        int bestDistance = Integer.MAX_VALUE;
        ThrowingConsumer<T> bestConsumer = null;

        for (Map.Entry<Class<? extends Throwable>, ThrowingConsumer<T>> entry : alternativeConsumers.entrySet()) {
            Class<? extends Throwable> candidateType = entry.getKey();
            if (candidateType.isAssignableFrom(exClass)) {
                int distance = calculateInheritanceDistance(exClass, candidateType);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestConsumer = entry.getValue();
                    if (distance == 0) break; // Exact match
                }
            }
        }

        return bestConsumer;
    }

    private int calculateInheritanceDistance(Class<?> from, Class<?> to) {
        int distance = 0;
        for (Class<?> current = from; current != null; current = current.getSuperclass(), distance++) {
            if (current == to) return distance;
        }
        return Integer.MAX_VALUE;
    }
}
