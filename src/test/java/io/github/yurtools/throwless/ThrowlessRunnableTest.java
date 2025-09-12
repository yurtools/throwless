package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import static io.github.yurtools.throwless.Throwless.*;

public class ThrowlessRunnableTest {

    @Test
    void genericHandleAndSwallowUnchecked() {
         Runnable r = runnable(() -> { throw new RuntimeException("boom"); })
            .onExceptionDo(cfg -> cfg
                .handle(t -> {}) // generic handler
                .swallow(RuntimeException.class)
            )
            .build();

        Assertions.assertDoesNotThrow(r::run);
    }

    @Test
    void sneakyRethrowByDefault() {
         Runnable r = runnable(() -> { throw new Exception("checked"); })
            .sneaky();

        Assertions.assertThrows(Exception.class, r::run);
    }
}
