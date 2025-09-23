package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.IntFunction;

import io.github.yurtools.throwless.primitives.IntBuilders.IntFunctionBuilder;

public class IntFunctionBuilderTest {

    @Test
    void typedMappingBeatsGenericAndExecuteRunsFirst() {
        ArrayList<String> events = new ArrayList<String>();

        IntFunction<String> f = new IntFunctionBuilder<String>(v -> { throw new java.io.FileNotFoundException("missing"); })
            .execute(t -> events.add("execute"))
            .onException(java.io.IOException.class, ex -> { events.add("typed-io"); return "{}"; })
            .onException(t -> { events.add("generic"); return "GEN"; })
            .build();

        String out = f.apply(42);
        Assertions.assertEquals("{}", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-io"), events);
    }

    @Test
    void wrapThenSneakyRethrowForUnhandled() {
        IntFunction<String> f = new IntFunctionBuilder<String>(v -> { throw new IOException("io"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .sneaky();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> f.apply(7));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void onExceptionUseWithConstantFallback() {
        IntFunction<String> f = new IntFunctionBuilder<String>(v -> { 
            if (v < 0) throw new IllegalArgumentException("negative value");
            return String.valueOf(v);
        })
        .onExceptionUse("ERROR")
        .build();

        Assertions.assertEquals("42", f.apply(42)); // normal case
        Assertions.assertEquals("ERROR", f.apply(-1)); // exception case
    }
}
