package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.Function;
import io.github.yurtools.throwless.Throwing.ThrowingFunction;

public final class FunctionBuilder<T,R> extends BaseReturning<R, FunctionBuilder<T,R>> {
    private final ThrowingFunction<T,R> f;
    FunctionBuilder(ThrowingFunction<T,R> f) { this.f = Objects.requireNonNull(f); }
    @Override protected FunctionBuilder<T,R> self() { return this; }
    public Function<T,R> build() { return t -> { try { return f.apply(t); } catch (Throwable e) { return handle(e); } }; }
    public Function<T,R> sneaky() { return build(); }
}
