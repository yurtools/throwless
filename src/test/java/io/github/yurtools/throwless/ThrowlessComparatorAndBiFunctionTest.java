package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import static io.github.yurtools.throwless.Throwless.*;

import java.util.Comparator;
import java.util.function.BiFunction;

public class ThrowlessComparatorAndBiFunctionTest {

    @Test
    void comparatorTypedRecoveryToEqual() {
         Comparator<String> cmp = comparator((String a, String b) -> {
                if ("bad".equals(a) || "bad".equals(b)) throw new NumberFormatException("nfe");
                return a.compareTo(b);
            })
            .onException(NumberFormatException.class, ex -> 0)
            .build();

        Assertions.assertEquals(0, cmp.compare("bad", "x"));
    }

    @Test
    void biFunctionTypedMapping() {
         BiFunction<String, String, String> bf = biFunction((String a, String b) -> {
                if (a == null || b == null) throw new java.io.IOException("io");
                return a + b;
            })
            .onException(java.io.IOException.class, ex -> "<io>")
            .build();

        Assertions.assertEquals("<io>", bf.apply(null, "x"));
    }

    @Test
    void biFunctionOnExceptionRun() {
         BiFunction<String, String, String> bf = biFunction((String a, String b) -> {
                if (a == null) throw new IllegalArgumentException("a is null");
                if (b == null) throw new IllegalStateException("b is null");
                return a + b;
            })
            .onExceptionRun(IllegalArgumentException.class, (a, b) -> "NULL_A:" + b)
            .onExceptionRun(IllegalStateException.class, (a, b) -> a + ":NULL_B")
            .build();

        Assertions.assertEquals("hello world", bf.apply("hello ", "world")); // normal case
        Assertions.assertEquals("NULL_A:world", bf.apply(null, "world")); // IllegalArgumentException with parameter reuse
        Assertions.assertEquals("hello:NULL_B", bf.apply("hello", null)); // IllegalStateException with parameter reuse
    }
}
