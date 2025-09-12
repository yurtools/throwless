package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.function.LongUnaryOperator;
import java.util.function.LongPredicate;
import java.util.function.LongConsumer;

import io.github.yurtools.throwless.primitives.LongBuilders.LongUnaryOperatorBuilder;
import io.github.yurtools.throwless.primitives.LongBuilders.LongPredicateBuilder;
import io.github.yurtools.throwless.primitives.LongBuilders.LongConsumerBuilder;

public class LongBuildersSmokeTest {

    @Test
    void unaryOperatorTypedMapping() {
        LongUnaryOperator op = new LongUnaryOperatorBuilder(v -> {
            if (v == 0) throw new ArithmeticException("/0");
            return v * 2;
        })
        .onException(cfg -> cfg.map(ArithmeticException.class, ex -> 0L))
        .build();

        Assertions.assertEquals(0L, op.applyAsLong(0));
        Assertions.assertEquals(4L, op.applyAsLong(2));
    }

    @Test
    void predicateGenericMapping() {
        LongPredicate p = new LongPredicateBuilder(v -> { throw new RuntimeException("err"); })
            .onExceptionDo(t -> false)
            .build();

        Assertions.assertFalse(p.test(1));
    }

    @Test
    void consumerSwallowUnchecked() {
        LongConsumer c = new LongConsumerBuilder(v -> { throw new RuntimeException("oops"); })
            .onExceptionDo(cfg -> cfg.swallow(RuntimeException.class))
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(5));
    }
}
