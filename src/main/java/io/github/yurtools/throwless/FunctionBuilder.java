package io.github.yurtools.throwless;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import io.github.yurtools.throwless.Throwing.ThrowingFunction;

public final class FunctionBuilder<T,R> extends BaseReturning<R, FunctionBuilder<T,R>> {
    private final ThrowingFunction<T,R> f;
    private final Map<Class<? extends Throwable>, ThrowingFunction<T,R>> alternativeFunctions = new HashMap<>();

    FunctionBuilder(ThrowingFunction<T,R> f) { this.f = Objects.requireNonNull(f); }
    @Override protected FunctionBuilder<T,R> self() { return this; }

    public Function<T,R> build() { 
        return t -> { 
            try { 
                return f.apply(t); 
            } catch (Throwable e) { 
                // First check if we have an alternative function for this exception type
                ThrowingFunction<T,R> altFunc = findBestAlternativeFunction(e);
                if (altFunc != null) {
                    try {
                        return altFunc.apply(t);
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

    public final <E extends Throwable> FunctionBuilder<T,R> onExceptionRun(Class<E> exceptionType, ThrowingFunction<T,R> alternativeFunction) {
        Objects.requireNonNull(exceptionType);
        Objects.requireNonNull(alternativeFunction);
        alternativeFunctions.put(exceptionType, alternativeFunction);
        return self();
    }

    public Function<T,R> sneaky() { return build(); }

    private ThrowingFunction<T,R> findBestAlternativeFunction(Throwable e) {
        Class<?> exClass = e.getClass();
        int bestDistance = Integer.MAX_VALUE;
        ThrowingFunction<T,R> bestFunction = null;

        for (Map.Entry<Class<? extends Throwable>, ThrowingFunction<T,R>> entry : alternativeFunctions.entrySet()) {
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
