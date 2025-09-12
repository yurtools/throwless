package io.github.yurtools.throwless.primitives;

import io.github.yurtools.throwless.*;
import io.github.yurtools.throwless.Throwing.*;
import java.util.Objects;
import java.util.function.*;

public final class IntBuilders {
    private IntBuilders() {}

    public static final class IntFunctionBuilder<R> extends BaseReturning<R, IntFunctionBuilder<R>> {
        private final ThrowingIntFunction<R> f;
        public IntFunctionBuilder(ThrowingIntFunction<R> f) { this.f = Objects.requireNonNull(f); }
        @Override protected IntFunctionBuilder<R> self() { return this; }
        public IntFunction<R> build() { return v -> { try { return f.apply(v); } catch (Throwable e) { return handle(e); } }; }
        public IntFunction<R> sneaky() { return build(); }
    }

    public static final class IntConsumerBuilder extends BaseVoid<IntConsumerBuilder> {
        private final ThrowingIntConsumer c;
        public IntConsumerBuilder(ThrowingIntConsumer c) { this.c = Objects.requireNonNull(c); }
        @Override protected IntConsumerBuilder self() { return this; }
        public IntConsumer build() { return v -> { try { c.accept(v); } catch (Throwable e) { handle(e); } }; }
        public IntConsumer sneaky() { return build(); }
    }

    public static final class IntPredicateBuilder extends BaseReturning<Boolean, IntPredicateBuilder> {
        private final ThrowingIntPredicate p;
        public IntPredicateBuilder(ThrowingIntPredicate p) { this.p = Objects.requireNonNull(p); }
        @Override protected IntPredicateBuilder self() { return this; }
        public IntPredicate build() { return v -> { try { return p.test(v); } catch (Throwable e) { return handle(e); } }; }
        public IntPredicate sneaky() { return build(); }
    }

    public static final class IntSupplierBuilder extends BaseReturning<Integer, IntSupplierBuilder> {
        private final ThrowingIntSupplier s;
        public IntSupplierBuilder(ThrowingIntSupplier s) { this.s = Objects.requireNonNull(s); }
        @Override protected IntSupplierBuilder self() { return this; }
        public IntSupplier build() { return () -> { try { return s.getAsInt(); } catch (Throwable e) { return handle(e); } }; }
        public IntSupplier sneaky() { return build(); }
    }

    public static final class IntUnaryOperatorBuilder extends BaseReturning<Integer, IntUnaryOperatorBuilder> {
        private final ThrowingIntUnaryOperator op;
        public IntUnaryOperatorBuilder(ThrowingIntUnaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected IntUnaryOperatorBuilder self() { return this; }
        public IntUnaryOperator build() { return v -> { try { return op.applyAsInt(v); } catch (Throwable e) { return handle(e); } }; }
        public IntUnaryOperator sneaky() { return build(); }
    }

    public static final class IntBinaryOperatorBuilder extends BaseReturning<Integer, IntBinaryOperatorBuilder> {
        private final ThrowingIntBinaryOperator op;
        public IntBinaryOperatorBuilder(ThrowingIntBinaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected IntBinaryOperatorBuilder self() { return this; }
        public IntBinaryOperator build() { return (a,b) -> { try { return op.applyAsInt(a,b); } catch (Throwable e) { return handle(e); } }; }
        public IntBinaryOperator sneaky() { return build(); }
    }
}
