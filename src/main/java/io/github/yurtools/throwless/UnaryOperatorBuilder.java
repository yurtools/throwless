package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.UnaryOperator;
import io.github.yurtools.throwless.Throwing.ThrowingUnaryOperator;

public final class UnaryOperatorBuilder<T> extends BaseReturning<T, UnaryOperatorBuilder<T>> {
    private final ThrowingUnaryOperator<T> op;
    UnaryOperatorBuilder(ThrowingUnaryOperator<T> op) { this.op = Objects.requireNonNull(op); }
    @Override protected UnaryOperatorBuilder<T> self() { return this; }
    public UnaryOperator<T> build() { return t -> { try { return op.apply(t); } catch (Throwable e) { return handle(e); } }; }
    public UnaryOperator<T> sneaky() { return build(); }
}
