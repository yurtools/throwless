package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.util.function.IntSupplier;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.IntBinaryOperator;

import io.github.yurtools.throwless.primitives.IntBuilders.IntSupplierBuilder;
import io.github.yurtools.throwless.primitives.IntBuilders.IntPredicateBuilder;
import io.github.yurtools.throwless.primitives.IntBuilders.IntUnaryOperatorBuilder;
import io.github.yurtools.throwless.primitives.IntBuilders.IntBinaryOperatorBuilder;

public class IntExtrasTest {

    @Test
    void supplierUseFallback() {
        IntSupplier s = new IntSupplierBuilder(() -> { throw new IOException("io"); })
            .onException(cfg -> cfg.use(123))
            .build();

        Assertions.assertEquals(123, s.getAsInt());
    }

    @Test
    void predicateTypedMapping() {
        IntPredicate p = new IntPredicateBuilder(v -> { throw new java.io.FileNotFoundException("fnf"); })
            .onException(cfg -> cfg
                .map(java.io.FileNotFoundException.class, ex -> true)
                .map(java.io.IOException.class, ex -> false)
            )
            .build();

        Assertions.assertTrue(p.test(5));
    }

    @Test
    void unaryOperatorGenericMapping() {
        IntUnaryOperator op = new IntUnaryOperatorBuilder(v -> { throw new IOException("io"); })
            .onExceptionDo(t -> 9)
            .build();

        Assertions.assertEquals(9, op.applyAsInt(10));
    }

    @Test
    void binaryOperatorWrapAndRethrow() {
        IntBinaryOperator op = new IntBinaryOperatorBuilder((a, b) -> { throw new IOException("io"); })
            .onException(cfg -> cfg.wrap(ex -> new IllegalStateException("wrapped", ex)))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> op.applyAsInt(1,2));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }
}
