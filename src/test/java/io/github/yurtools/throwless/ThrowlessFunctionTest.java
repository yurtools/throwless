package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import static io.github.yurtools.throwless.Throwless.*;

public class ThrowlessFunctionTest {

    @Test
    void typedMappingBeatsGeneric() {
        ArrayList<String> events = new ArrayList<String>();

        Function<String, String> fn = function((String s) -> { if(true) throw new FileNotFoundException("missing"); return ""; })
            .onException(cfg -> cfg
                .execute(t -> events.add("execute"))
                .map(IOException.class, ex -> { events.add("typed-io"); return "{}"; })
                .map(t -> { events.add("generic"); return "GEN"; })
            )
            .build();

        String out = fn.apply("x");
        Assertions.assertEquals("{}", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-io"), events);
    }

    @Test
    void executeRunsFirstEvenIfItThrows() {
        ArrayList<String> events = new ArrayList<String>();

         Function<String, String> fn = function((String s) -> { if(true) throw new FileNotFoundException("missing"); return ""; })
            .onException(cfg -> cfg
                .execute(t -> { events.add("execute"); throw new RuntimeException("boom"); })
                .map(FileNotFoundException.class, ex -> { events.add("typed-fnf"); return "OK"; })
            )
            .build();

        String out = fn.apply("x");
        Assertions.assertEquals("OK", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-fnf"), events);
    }

    @Test
    void wrapThenSneakyRethrowForUnhandled() {
         Function<String, Object> fn = function((String s) -> { throw new IOException("io"); })
            .onException(cfg -> cfg
                .wrap(ex -> new IllegalStateException("wrapped", ex))
            )
            .sneaky();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> fn.apply("x"));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void constantFallbackViaUse() {
        Function<String, Object> fn = function((String s) -> { throw new IOException("io"); })
            .onException(cfg -> cfg.use("<fb>"))
            .build();

        Assertions.assertEquals("<fb>", fn.apply("x"));
    }

    @Test
    void genericOutsideDslHelperWorks() {
        Function<String, Object> fn = function((String s) -> { throw new IOException("io"); })
            .onExceptionDo(t -> "GEN")
            .build();

        Assertions.assertEquals("GEN", fn.apply("x"));
    }
}
