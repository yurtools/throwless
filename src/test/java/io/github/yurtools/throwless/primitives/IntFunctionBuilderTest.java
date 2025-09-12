package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;

import io.github.yurtools.throwless.primitives.IntBuilders.IntFunctionBuilder;

public class IntFunctionBuilderTest {

    @Test
    void typedMappingBeatsGenericAndExecuteRunsFirst() {
        ArrayList<String> events = new ArrayList<String>();

        IntFunction<String> f = new IntFunctionBuilder<String>(v -> { throw new java.io.FileNotFoundException("missing"); })
            .onException(cfg -> cfg
                .execute(t -> events.add("execute"))
                .map(java.io.IOException.class, ex -> { events.add("typed-io"); return "{}"; })
                .map(t -> { events.add("generic"); return "GEN"; })
            )
            .build();

        String out = f.apply(42);
        Assertions.assertEquals("{}", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-io"), events);
    }

    @Test
    void wrapThenSneakyRethrowForUnhandled() {
        IntFunction<String> f = new IntFunctionBuilder<String>(v -> { throw new IOException("io"); })
            .onException(cfg -> cfg
                .wrap(ex -> new IllegalStateException("wrapped", ex))
            )
            .sneaky();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> f.apply(7));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }
}
