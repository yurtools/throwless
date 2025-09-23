package io.github.yurtools.throwless.primitives;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.function.ToIntFunction;
import java.util.function.ToLongBiFunction;
import java.util.function.ToLongFunction;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToIntBiFunction;

import io.github.yurtools.throwless.primitives.ToNumberFunctionBuilders.ToIntFunctionBuilder;
import io.github.yurtools.throwless.primitives.ToNumberFunctionBuilders.ToLongFunctionBuilder;
import io.github.yurtools.throwless.primitives.ToNumberFunctionBuilders.ToIntBiFunctionBuilder;
import io.github.yurtools.throwless.primitives.ToNumberFunctionBuilders.ToLongBiFunctionBuilder;
import io.github.yurtools.throwless.primitives.ToNumberFunctionBuilders.ToDoubleBiFunctionBuilder;

public class ToNumberFunctionBuildersTest {

    @Test
    void toIntFunctionTypedMapping() {
        ToIntFunction<String> f = new ToIntFunctionBuilder<String>(s -> {
            if (s == null) throw new java.lang.NullPointerException("npe");
            return Integer.parseInt(s);
        })
        .onException(NumberFormatException.class, ex -> -1)
        .onException(NullPointerException.class, ex -> 0)
        .build();

        Assertions.assertEquals(-1, f.applyAsInt("not-a-number"));
        Assertions.assertEquals(0, f.applyAsInt(null));
    }

    @Test
    void toLongFunctionGenericMapping() {
        ToLongFunction<String> f = new ToLongFunctionBuilder<String>(s -> { throw new RuntimeException("err"); })
            .onExceptionDo(t -> 42L)
            .build();

        Assertions.assertEquals(42L, f.applyAsLong("anything"));
    }

    @Test
    void biVariantsWork() {
        ToIntBiFunction<String, String> f1 = new ToIntBiFunctionBuilder<String,String>((a,b) -> { throw new NumberFormatException("nfe"); })
            .onException(NumberFormatException.class, ex -> -7)
            .build();
        ToLongBiFunction<String, String> f2 = new ToLongBiFunctionBuilder<String,String>((a,b) -> { throw new RuntimeException("oops"); })
            .onExceptionDo(t -> 9L)
            .build();
        ToDoubleBiFunction<String, String> f3 = new ToDoubleBiFunctionBuilder<String,String>((a,b) -> { throw new IllegalStateException("e"); })
            .onExceptionDo(t -> -2.5)
            .build();

        Assertions.assertEquals(-7, f1.applyAsInt("x","y"));
        Assertions.assertEquals(9L, f2.applyAsLong("x","y"));
        Assertions.assertEquals(-2.5, f3.applyAsDouble("x","y"), 0.0);
    }

    @Test
    void toIntFunctionWithConstantFallback() {
        ToIntFunction<String> f = new ToIntFunctionBuilder<String>(s -> Integer.parseInt(s))
            .onExceptionUse(-999)
            .build();

        Assertions.assertEquals(42, f.applyAsInt("42")); // normal case
        Assertions.assertEquals(-999, f.applyAsInt("not-a-number")); // exception case
    }
}
