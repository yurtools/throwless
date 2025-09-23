package io.github.yurtools.throwless;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import io.github.yurtools.throwless.Throwing.ThrowingSupplier;

public final class SupplierBuilder<R> extends BaseReturning<R, SupplierBuilder<R>> {
    private final ThrowingSupplier<R> s;
    private final Map<Class<? extends Throwable>, ThrowingSupplier<R>> alternativeSuppliers = new HashMap<>();

    SupplierBuilder(ThrowingSupplier<R> s) { this.s = Objects.requireNonNull(s); }
    @Override protected SupplierBuilder<R> self() { return this; }

    public Supplier<R> build() { 
        return () -> { 
            try { 
                return s.get(); 
            } catch (Throwable e) { 
                // First check if we have an alternative supplier for this exception type
                ThrowingSupplier<R> altSupplier = findBestAlternativeSupplier(e);
                if (altSupplier != null) {
                    try {
                        return altSupplier.get();
                    } catch (Throwable altEx) {
                        // If the alternative supplier also throws, handle that exception normally
                        return handle(altEx);
                    }
                }
                // No alternative supplier found, use normal exception handling
                return handle(e); 
            } 
        }; 
    }

    public Supplier<R> sneaky() { return build(); }

    public final <E extends Throwable> SupplierBuilder<R> onExceptionRun(Class<E> exceptionType, ThrowingSupplier<R> alternativeSupplier) {
        Objects.requireNonNull(exceptionType);
        Objects.requireNonNull(alternativeSupplier);
        alternativeSuppliers.put(exceptionType, alternativeSupplier);
        return self();
    }

    private ThrowingSupplier<R> findBestAlternativeSupplier(Throwable e) {
        Class<?> exClass = e.getClass();
        int bestDistance = Integer.MAX_VALUE;
        ThrowingSupplier<R> bestSupplier = null;

        for (Map.Entry<Class<? extends Throwable>, ThrowingSupplier<R>> entry : alternativeSuppliers.entrySet()) {
            Class<? extends Throwable> candidateType = entry.getKey();
            if (candidateType.isAssignableFrom(exClass)) {
                int distance = calculateInheritanceDistance(exClass, candidateType);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestSupplier = entry.getValue();
                    if (distance == 0) break; // Exact match
                }
            }
        }

        return bestSupplier;
    }

    private int calculateInheritanceDistance(Class<?> from, Class<?> to) {
        int distance = 0;
        for (Class<?> current = from; current != null; current = current.getSuperclass(), distance++) {
            if (current == to) return distance;
        }
        return Integer.MAX_VALUE;
    }
}
