package io.github.yurtools.throwless;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import io.github.yurtools.throwless.Throwing.ThrowingBiFunction;

public final class BiFunctionBuilder<T,U,R> extends BaseReturning<R, BiFunctionBuilder<T,U,R>> {
    private final ThrowingBiFunction<T,U,R> f;
    private final Map<Class<? extends Throwable>, ThrowingBiFunction<T,U,R>> alternativeFunctions = new HashMap<>();

    BiFunctionBuilder(ThrowingBiFunction<T,U,R> f) { this.f = Objects.requireNonNull(f); }
    @Override protected BiFunctionBuilder<T,U,R> self() { return this; }

    public BiFunction<T,U,R> build() { 
        return (t,u) -> { 
            try { 
                return f.apply(t,u); 
            } catch (Throwable e) { 
                // First check if we have an alternative function for this exception type
                ThrowingBiFunction<T,U,R> altFunc = findBestAlternativeFunction(e);
                if (altFunc != null) {
                    try {
                        return altFunc.apply(t,u);
                    } catch (Throwable altEx) {
                        // If the alternative function also throws, handle that exception normally
                        return handle(altEx);
                    }
                }
                // No alternative function found, use normal exception handling
                return handle(e); 
            } 
        }; 
    }

    public BiFunction<T,U,R> sneaky() { return build(); }

    public final <E extends Throwable> BiFunctionBuilder<T,U,R> onExceptionRun(Class<E> exceptionType, ThrowingBiFunction<T,U,R> alternativeFunction) {
        Objects.requireNonNull(exceptionType);
        Objects.requireNonNull(alternativeFunction);
        alternativeFunctions.put(exceptionType, alternativeFunction);
        return self();
    }

    private ThrowingBiFunction<T,U,R> findBestAlternativeFunction(Throwable e) {
        Class<?> exClass = e.getClass();
        int bestDistance = Integer.MAX_VALUE;
        ThrowingBiFunction<T,U,R> bestFunction = null;

        for (Map.Entry<Class<? extends Throwable>, ThrowingBiFunction<T,U,R>> entry : alternativeFunctions.entrySet()) {
            Class<? extends Throwable> candidateType = entry.getKey();
            if (candidateType.isAssignableFrom(exClass)) {
                int distance = calculateInheritanceDistance(exClass, candidateType);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestFunction = entry.getValue();
                    if (distance == 0) break; // Exact match
                }
            }
        }

        return bestFunction;
    }

    private int calculateInheritanceDistance(Class<?> from, Class<?> to) {
        int distance = 0;
        for (Class<?> current = from; current != null; current = current.getSuperclass(), distance++) {
            if (current == to) return distance;
        }
        return Integer.MAX_VALUE;
    }
}
