package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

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
        AtomicReference<String> seen = new AtomicReference<String>();
        ObjIntConsumer<String> c = new ObjIntConsumerBuilder<String>((s, v) -> { throw new java.lang.IllegalArgumentException("iae"); })
            .onExceptionDo(cfg -> cfg
                .handle(IllegalArgumentException.class, ex -> seen.set("iae"))
                .swallow(IllegalArgumentException.class)
            )
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x", 1));
        Assertions.assertEquals("iae", seen.get());
    }

    @Test
    void objLongGenericHandlerWhenNoTyped() {
        ObjLongConsumer<String> c = new ObjLongConsumerBuilder<String>((s, v) -> { throw new RuntimeException("oops"); })
            .onExceptionDo(cfg -> cfg.handle(t -> {}))
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x", 2L));
    }

    @Test
    void objDoubleWrapBeforeRethrow() {
        ObjDoubleConsumer<String> c = new ObjDoubleConsumerBuilder<String>((s, v) -> { throw new java.io.EOFException("eof"); })
            .onExceptionDo(cfg -> cfg.wrap(ex -> new IllegalStateException("wrapped", ex)))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept("x", 2.0));
        Assertions.assertTrue(ex.getCause() instanceof java.io.EOFException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }
}
