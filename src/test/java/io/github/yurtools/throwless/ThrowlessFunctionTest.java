package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Function;

import static io.github.yurtools.throwless.Throwless.*;

public class ThrowlessFunctionTest {

    @Test
    void typedMappingBeatsGeneric() {
        ArrayList<String> events = new ArrayList<String>();

        Function<String, String> fn = function((String s) -> { if(true) throw new FileNotFoundException("missing"); return ""; })
            .execute(t -> events.add("execute"))
            .onException(IOException.class, ex -> { events.add("typed-io"); return "{}"; })
            .onException(t -> { events.add("generic"); return "GEN"; })
            .build();

        String out = fn.apply("x");
        Assertions.assertEquals("{}", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-io"), events);
    }

    @Test
    void executeRunsFirstEvenIfItThrows() {
        ArrayList<String> events = new ArrayList<String>();

         Function<String, String> fn = function((String s) -> { if(true) throw new FileNotFoundException("missing"); return ""; })
            .execute(t -> { events.add("execute"); throw new RuntimeException("boom"); })
            .onException(FileNotFoundException.class, ex -> { events.add("typed-fnf"); return "OK"; })
            .build();

        String out = fn.apply("x");
        Assertions.assertEquals("OK", out);
        Assertions.assertEquals(Arrays.asList("execute", "typed-fnf"), events);
    }

    @Test
    void wrapThenSneakyRethrowForUnhandled() {
         Function<String, Object> fn = function((String s) -> { throw new IOException("io"); })
            .wrapException(ex -> new IllegalStateException("wrapped", ex))
            .build();

        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> fn.apply("x"));
        Assertions.assertTrue(ex.getCause() instanceof IOException);
        Assertions.assertEquals("wrapped", ex.getMessage());
    }

    @Test
    void constantFallbackViaUse() {
        Function<String, Object> fn = function((String s) -> { throw new IOException("io"); })
            .onExceptionUse("<fb>")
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

    @Test
    void onExceptionRunWithParameterReuse() {
        Function<String, Integer> fn = function((String s) -> {
            if ("fail".equals(s)) throw new IllegalArgumentException("bad input");
            return s.length();
        })
        .onExceptionRun(IllegalArgumentException.class, s -> s.hashCode())
        .onExceptionUse(0)
        .build();

        Assertions.assertEquals(4, (int) fn.apply("test")); // normal case
        Assertions.assertEquals("fail".hashCode(), (int) fn.apply("fail")); // exception case with parameter reuse
        Assertions.assertEquals(0, (int) fn.apply(null)); // different exception falls back to default
    }

    @Test
    void onExceptionRunChaining() {
        Function<String, String> fn = function((String s) -> {
            if ("io".equals(s)) throw new IOException("io error");
            if ("arg".equals(s)) throw new IllegalArgumentException("arg error");
            return s.toUpperCase();
        })
        .onExceptionRun(IOException.class, s -> "IO:" + s)
        .onExceptionRun(IllegalArgumentException.class, s -> "ARG:" + s)
        .build();

        Assertions.assertEquals("HELLO", fn.apply("hello")); // normal case
        Assertions.assertEquals("IO:io", fn.apply("io")); // IOException handled with parameter reuse
        Assertions.assertEquals("ARG:arg", fn.apply("arg")); // IllegalArgumentException handled with parameter reuse
    }
}
