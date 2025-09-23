package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.EOFException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.ObjIntConsumer;
import java.util.function.ObjLongConsumer;
import java.util.function.ObjDoubleConsumer;

import io.github.yurtools.throwless.primitives.ObjConsumersBuilders.ObjIntConsumerBuilder;
import io.github.yurtools.throwless.primitives.ObjConsumersBuilders.ObjLongConsumerBuilder;
import io.github.yurtools.throwless.primitives.ObjConsumersBuilders.ObjDoubleConsumerBuilder;

public class ObjConsumersBuildersTest {

    @Test
    void objIntTypedHandleAndSwallow() {
        AtomicReference<String> seen = new AtomicReference<>();
        ObjIntConsumer<String> c = new ObjIntConsumerBuilder<String>((s, v) -> { throw new java.lang.IllegalArgumentException("iae"); })
            .onException(IllegalArgumentException.class, ex -> seen.set("iae"))
            .swallow(IllegalArgumentException.class)
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x", 1));
        Assertions.assertEquals("iae", seen.get());
    }

    @Test
    void objLongGenericHandlerWhenNoTyped() {
        ObjLongConsumer<String> c = new ObjLongConsumerBuilder<String>((s, v) -> { throw new RuntimeException("oops"); })
            .onException(t -> {})
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x", 2L));
    }

    @Test
    void objDoubleWrapBeforeRethrow() {
        ObjDoubleConsumer<String> c = new ObjDoubleConsumerBuilder<String>((s, v) -> { throw new java.io.EOFException("eof"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept("x", 2.0));
        Assertions.assertInstanceOf(EOFException.class, ex.getCause());
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void objIntExecuteAndHandle() {
        ArrayList<String> events = new ArrayList<>();
        ObjIntConsumer<String> c = new ObjIntConsumerBuilder<String>((s, v) -> { 
            throw new NumberFormatException("bad number: " + s + "," + v); 
        })
        .execute(t -> events.add("execute"))
        .onException(NumberFormatException.class, ex -> events.add("handle-nfe"))
        .build();

        Assertions.assertDoesNotThrow(() -> c.accept("abc", 42));
        Assertions.assertEquals(Arrays.asList("execute", "handle-nfe"), events);
    }
}
