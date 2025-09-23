package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static io.github.yurtools.throwless.Throwless.*;

public class ThrowlessRunnableTest {

    @Test
    void genericHandleAndSwallowUnchecked() {
         Runnable r = runnable(() -> { throw new RuntimeException("boom"); })
            .onException(t -> {}) // generic handler
            .swallow(RuntimeException.class)
            .build();

        Assertions.assertDoesNotThrow(r::run);
    }

    @Test
    void sneakyRethrowByDefault() {
         Runnable r = runnable(() -> { throw new Exception("checked"); })
            .sneaky();

        Assertions.assertThrows(Exception.class, r::run);
    }

    @Test
    void runnableTypedHandler() {
        ArrayList<String> events = new ArrayList<>();

        Runnable r = runnable(() -> { throw new IllegalStateException("ise"); })
            .execute(t -> events.add("execute"))
            .onException(IllegalStateException.class, ex -> events.add("typed-ise"))
            .build();

        r.run();
        Assertions.assertEquals(Arrays.asList("execute", "typed-ise"), events);
    }

    @Test
    void runnableSwallowAll() {
        ArrayList<String> events = new ArrayList<>();

        Runnable r = runnable(() -> { if(true) throw new RuntimeException("boom"); events.add("should-not-reach"); })
            .execute(t -> events.add("execute"))
            .swallow() // swallow everything
            .build();

        r.run(); // no exception
        Assertions.assertEquals(Collections.singletonList("execute"), events);
    }

    @Test
    void runnableWrapAndRethrow() {
        Runnable r = runnable(() -> { throw new java.io.IOException("io"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, r::run);
        Assertions.assertInstanceOf(IOException.class, ex.getCause());
    }

    @Test
    void onExceptionRunAlternativeTask() {
        ArrayList<String> tasks = new ArrayList<>();

        Runnable r = runnable(() -> {
                tasks.add("primary");
                throw new IllegalStateException("primary failed");
            })
            .onExceptionRun(IllegalStateException.class, () -> {
                tasks.add("backup");
                // backup task succeeds
            })
            .build();

        r.run();
        Assertions.assertEquals(Arrays.asList("primary", "backup"), tasks);
    }
}
