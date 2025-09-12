package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.BiFunction;
import io.github.yurtools.throwless.Throwing.ThrowingBiFunction;

public final class BiFunctionBuilder<T,U,R> extends BaseReturning<R, BiFunctionBuilder<T,U,R>> {
    private final ThrowingBiFunction<T,U,R> f;
    BiFunctionBuilder(ThrowingBiFunction<T,U,R> f) { this.f = Objects.requireNonNull(f); }
    @Override protected BiFunctionBuilder<T,U,R> self() { return this; }
    public BiFunction<T,U,R> build() { return (t,u) -> { try { return f.apply(t,u); } catch (Throwable e) { return handle(e); } }; }
    public BiFunction<T,U,R> sneaky() { return build(); }
}
