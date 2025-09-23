package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.EOFException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntConsumer;

import io.github.yurtools.throwless.primitives.IntBuilders.IntConsumerBuilder;

public class IntConsumerBuilderTest {

    @Test
    void typedHandleAndSelectiveSwallow() {
        AtomicReference<String> seen = new AtomicReference<>();

        IntConsumer c = new IntConsumerBuilder(v -> { throw new java.io.FileNotFoundException("fnf"); })
            .onException(java.io.FileNotFoundException.class, ex -> seen.set("fnf"))
            .onException(java.io.IOException.class, ex -> seen.set("io"))
            .swallow(java.io.FileNotFoundException.class) // swallow only FNF
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(1));
        Assertions.assertEquals("fnf", seen.get());
    }

    @Test
    void swallowAllWithEmptyVarargs() {
        IntConsumer c = new IntConsumerBuilder(v -> { throw new Exception("boom"); })
            .swallow() // swallow all exceptions
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(1));
    }

    @Test
    void wrapBeforeRethrowWhenNotSwallowed() {
        IntConsumer c = new IntConsumerBuilder(v -> { throw new java.io.EOFException("eof"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept(1));
        Assertions.assertInstanceOf(EOFException.class, ex.getCause());
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void executeAndGenericHandler() {
        ArrayList<String> events = new ArrayList<>();

        IntConsumer c = new IntConsumerBuilder(v -> { throw new RuntimeException("error: " + v); })
            .execute(t -> events.add("execute"))
            .onException(t -> events.add("handle"))
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept(42));
        Assertions.assertEquals(Arrays.asList("execute", "handle"), events);
    }
}
