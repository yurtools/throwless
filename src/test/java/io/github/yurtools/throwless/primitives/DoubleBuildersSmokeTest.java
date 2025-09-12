package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleConsumer;

import io.github.yurtools.throwless.primitives.DoubleBuilders.DoubleBinaryOperatorBuilder;
import io.github.yurtools.throwless.primitives.DoubleBuilders.DoubleSupplierBuilder;
import io.github.yurtools.throwless.primitives.DoubleBuilders.DoubleConsumerBuilder;

public class DoubleBuildersSmokeTest {

    @Test
    void binaryOperatorGenericMapping() {
        DoubleBinaryOperator op = new DoubleBinaryOperatorBuilder((a,b) -> { throw new IOException("io"); })
            .onExceptionDo(t -> -1.0)
            .build();

        Assertions.assertEquals(-1.0, op.applyAsDouble(1,2), 0.0);
    }

    @Test
    void supplierUseFallback() {
        DoubleSupplier s = new DoubleSupplierBuilder(() -> { throw new IOException("io"); })
            .onException(cfg -> cfg.use(3.14))
            .build();

        Assertions.assertEquals(3.14, s.getAsDouble(), 0.0);
    }

    @Test
    void consumerWrapBeforeRethrow() {
        DoubleConsumer c = new DoubleConsumerBuilder(v -> { throw new IOException("io"); })
            .onExceptionDo(cfg -> cfg.wrap(ex -> new IllegalStateException("wrapped", ex)))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept(1.0));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }
}
