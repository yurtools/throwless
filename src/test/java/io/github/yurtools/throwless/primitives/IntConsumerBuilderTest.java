package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntConsumer;

import io.github.yurtools.throwless.primitives.IntBuilders.IntConsumerBuilder;

public class IntConsumerBuilderTest {

    @Test
    void typedHandleAndSelectiveSwallow() {
        AtomicReference<String> seen = new AtomicReference<String>();

        IntConsumer c = new IntConsumerBuilder(v -> { throw new java.io.FileNotFoundException("fnf"); })
            .onExceptionDo(cfg -> cfg
                .handle(java.io.FileNotFoundException.class, ex -> seen.set("fnf"))
                .handle(java.io.IOException.class, ex -> seen.set("io"))
                .swallow(java.io.FileNotFoundException.class) // swallow only FNF
            )
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(1));
        Assertions.assertEquals("fnf", seen.get());
    }

    @Test
    void swallowAllWithEmptyVarargs() {
        IntConsumer c = new IntConsumerBuilder(v -> { throw new Exception("boom"); })
            .onExceptionDo(cfg -> cfg
                .swallow() // swallow all exceptions
            )
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(1));
    }

    @Test
    void wrapBeforeRethrowWhenNotSwallowed() {
        IntConsumer c = new IntConsumerBuilder(v -> { throw new java.io.EOFException("eof"); })
            .onExceptionDo(cfg -> cfg
                .wrap(ex -> new IllegalStateException("wrapped", ex))
            )
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept(1));
        Assertions.assertTrue(ex.getCause() instanceof java.io.EOFException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }
}
