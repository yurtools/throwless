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
            .onException(cfg -> cfg
                .map(NumberFormatException.class, ex -> 0)
            )
            .build();

        Assertions.assertEquals(0, cmp.compare("bad", "x"));
    }

    @Test
    void biFunctionTypedMapping() {
         BiFunction<String, String, String> bf = biFunction((String a, String b) -> {
                if (a == null || b == null) throw new java.io.IOException("io");
                return a + b;
            })
            .onException(cfg -> cfg
                .map(java.io.IOException.class, ex -> "<io>")
            )
            .build();

        Assertions.assertEquals("<io>", bf.apply(null, "x"));
    }
}
