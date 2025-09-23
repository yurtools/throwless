package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static io.github.yurtools.throwless.Throwless.*;

public class ThrowlessConsumerTest {

    @Test
    void typedHandleAndSwallowSelected() {
        AtomicReference<String> seen = new AtomicReference<>();

         Consumer<String> c = consumer((String s) -> { throw new FileNotFoundException("missing"); })
            .onException(FileNotFoundException.class, ex -> seen.set("fnf"))
            .onException(IOException.class, ex -> seen.set("io"))
            .swallow(FileNotFoundException.class) // swallow only fnf
            .build();

        // should not throw, because FNF is swallowed
        Assertions.assertDoesNotThrow(() -> c.accept("x"));
        Assertions.assertEquals("fnf", seen.get());
    }

    @Test
    void genericHandlerWhenNoTyped() {
        AtomicReference<String> seen = new AtomicReference<>();
        Consumer<String> c = consumer((String s) -> { throw new IllegalArgumentException("oops"); })
            .onException(t -> seen.set("gen"))
            .build();

        Assertions.assertDoesNotThrow(() -> {
            try { c.accept("x"); } catch (Throwable e) { throw new RuntimeException(e); }
        });
        Assertions.assertEquals("gen", seen.get());
    }

    @Test
    void swallowAllWithEmptyVarargs() {
        Consumer<Object> c = consumer((Object o) -> { throw new Exception("boom"); })
            .swallow() // swallow all exceptions
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x"));
    }

    @Test
    void wrapBeforeRethrowWhenNotSwallowed() {
        Consumer<Object> c = consumer((Object o) -> { throw new EOFException("eof"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> c.accept("x"));
        Assertions.assertInstanceOf(EOFException.class, ex.getCause());
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void varargTypedHandleRegistersForMultipleTypes() {
        AtomicReference<String> seen = new AtomicReference<>();

        Consumer<Object> c = consumer((Object o) -> {
                if ("io".equals(o)) throw new IOException("io");
                else throw new IllegalArgumentException("iae");
            })
            .onException(t -> seen.set("typed-vararg"), IOException.class, IllegalArgumentException.class)
            .swallow(IOException.class, IllegalArgumentException.class)
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("io"));
        Assertions.assertEquals("typed-vararg", seen.get());
        seen.set(null);
        Assertions.assertDoesNotThrow(() -> c.accept("iae"));
        Assertions.assertEquals("typed-vararg", seen.get());
    }

    @Test
    void onExceptionRunWithParameterReuse() {
        ArrayList<String> logs = new ArrayList<>();

        Consumer<String> logger = consumer((String msg) -> {
                logs.add("PRIMARY:" + msg);
                if ("fail".equals(msg)) throw new IOException("write failed");
            })
            .onExceptionRun(IOException.class, msg -> {
                logs.add("BACKUP:" + msg);
                // Simulate backup logging that doesn't throw
            })
            .build();

        // Normal case
        logger.accept("info");
        Assertions.assertEquals(Collections.singletonList("PRIMARY:info"), logs);

        // Exception case with parameter reuse
        logs.clear();
        logger.accept("fail");
        Assertions.assertEquals(Arrays.asList("PRIMARY:fail", "BACKUP:fail"), logs);
    }

    @Test
    void executeAndTypedHandlerChaining() {
        ArrayList<String> events = new ArrayList<>();

        Consumer<String> c = consumer((String s) -> { throw new IllegalArgumentException("bad input"); })
            .execute(t -> events.add("execute"))
            .onException(IllegalArgumentException.class, ex -> events.add("typed-iae"))
            .onException(t -> events.add("generic"))
            .build();

        Assertions.assertDoesNotThrow(() -> c.accept("x"));
        Assertions.assertEquals(Arrays.asList("execute", "typed-iae"), events);
    }
}
