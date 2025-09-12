package io.github.yurtools.throwless.primitives;

import io.github.yurtools.throwless.*;
import io.github.yurtools.throwless.Throwing.*;
import java.util.Objects;
import java.util.function.*;

public final class DoubleBuilders {
    private DoubleBuilders() {}

    public static final class DoubleFunctionBuilder<R> extends BaseReturning<R, DoubleFunctionBuilder<R>> {
        private final ThrowingDoubleFunction<R> f;
        public DoubleFunctionBuilder(ThrowingDoubleFunction<R> f) { this.f = Objects.requireNonNull(f); }
        @Override protected DoubleFunctionBuilder<R> self() { return this; }
        public DoubleFunction<R> build() { return v -> { try { return f.apply(v); } catch (Throwable e) { return handle(e); } }; }
        public DoubleFunction<R> sneaky() { return build(); }
    }

    public static final class DoubleConsumerBuilder extends BaseVoid<DoubleConsumerBuilder> {
        private final ThrowingDoubleConsumer c;
        public DoubleConsumerBuilder(ThrowingDoubleConsumer c) { this.c = Objects.requireNonNull(c); }
        @Override protected DoubleConsumerBuilder self() { return this; }
        public DoubleConsumer build() { return v -> { try { c.accept(v); } catch (Throwable e) { handle(e); } }; }
        public DoubleConsumer sneaky() { return build(); }
    }

    public static final class DoublePredicateBuilder extends BaseReturning<Boolean, DoublePredicateBuilder> {
        private final ThrowingDoublePredicate p;
        public DoublePredicateBuilder(ThrowingDoublePredicate p) { this.p = Objects.requireNonNull(p); }
        @Override protected DoublePredicateBuilder self() { return this; }
        public DoublePredicate build() { return v -> { try { return p.test(v); } catch (Throwable e) { return handle(e); } }; }
        public DoublePredicate sneaky() { return build(); }
    }

    public static final class DoubleSupplierBuilder extends BaseReturning<Double, DoubleSupplierBuilder> {
        private final ThrowingDoubleSupplier s;
        public DoubleSupplierBuilder(ThrowingDoubleSupplier s) { this.s = Objects.requireNonNull(s); }
        @Override protected DoubleSupplierBuilder self() { return this; }
        public DoubleSupplier build() { return () -> { try { return s.getAsDouble(); } catch (Throwable e) { return handle(e); } }; }
        public DoubleSupplier sneaky() { return build(); }
    }

    public static final class DoubleUnaryOperatorBuilder extends BaseReturning<Double, DoubleUnaryOperatorBuilder> {
        private final ThrowingDoubleUnaryOperator op;
        public DoubleUnaryOperatorBuilder(ThrowingDoubleUnaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected DoubleUnaryOperatorBuilder self() { return this; }
        public DoubleUnaryOperator build() { return v -> { try { return op.applyAsDouble(v); } catch (Throwable e) { return handle(e); } }; }
        public DoubleUnaryOperator sneaky() { return build(); }
    }

    public static final class DoubleBinaryOperatorBuilder extends BaseReturning<Double, DoubleBinaryOperatorBuilder> {
        private final ThrowingDoubleBinaryOperator op;
        public DoubleBinaryOperatorBuilder(ThrowingDoubleBinaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected DoubleBinaryOperatorBuilder self() { return this; }
        public DoubleBinaryOperator build() { return (a,b) -> { try { return op.applyAsDouble(a,b); } catch (Throwable e) { return handle(e); } }; }
        public DoubleBinaryOperator sneaky() { return build(); }
    }
}
