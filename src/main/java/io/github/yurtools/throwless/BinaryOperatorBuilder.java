package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.BinaryOperator;
import io.github.yurtools.throwless.Throwing.ThrowingBinaryOperator;

public final class BinaryOperatorBuilder<T> extends BaseReturning<T, BinaryOperatorBuilder<T>> {
    private final ThrowingBinaryOperator<T> op;
    BinaryOperatorBuilder(ThrowingBinaryOperator<T> op) { this.op = Objects.requireNonNull(op); }
    @Override protected BinaryOperatorBuilder<T> self() { return this; }
    public BinaryOperator<T> build() { return (a,b) -> { try { return op.apply(a,b); } catch (Throwable e) { return handle(e); } }; }
    public BinaryOperator<T> sneaky() { return build(); }
}
