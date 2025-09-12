package io.github.yurtools.throwless.primitives;

import io.github.yurtools.throwless.*;
import io.github.yurtools.throwless.Throwing.*;
import java.util.Objects;
import java.util.function.*;

public final class LongBuilders {
    private LongBuilders() {}

    public static final class LongFunctionBuilder<R> extends BaseReturning<R, LongFunctionBuilder<R>> {
        private final ThrowingLongFunction<R> f;
        public LongFunctionBuilder(ThrowingLongFunction<R> f) { this.f = Objects.requireNonNull(f); }
        @Override protected LongFunctionBuilder<R> self() { return this; }
        public LongFunction<R> build() { return v -> { try { return f.apply(v); } catch (Throwable e) { return handle(e); } }; }
        public LongFunction<R> sneaky() { return build(); }
    }

    public static final class LongConsumerBuilder extends BaseVoid<LongConsumerBuilder> {
        private final ThrowingLongConsumer c;
        public LongConsumerBuilder(ThrowingLongConsumer c) { this.c = Objects.requireNonNull(c); }
        @Override protected LongConsumerBuilder self() { return this; }
        public LongConsumer build() { return v -> { try { c.accept(v); } catch (Throwable e) { handle(e); } }; }
        public LongConsumer sneaky() { return build(); }
    }

    public static final class LongPredicateBuilder extends BaseReturning<Boolean, LongPredicateBuilder> {
        private final ThrowingLongPredicate p;
        public LongPredicateBuilder(ThrowingLongPredicate p) { this.p = Objects.requireNonNull(p); }
        @Override protected LongPredicateBuilder self() { return this; }
        public LongPredicate build() { return v -> { try { return p.test(v); } catch (Throwable e) { return handle(e); } }; }
        public LongPredicate sneaky() { return build(); }
    }

    public static final class LongSupplierBuilder extends BaseReturning<Long, LongSupplierBuilder> {
        private final ThrowingLongSupplier s;
        public LongSupplierBuilder(ThrowingLongSupplier s) { this.s = Objects.requireNonNull(s); }
        @Override protected LongSupplierBuilder self() { return this; }
        public LongSupplier build() { return () -> { try { return s.getAsLong(); } catch (Throwable e) { return handle(e); } }; }
        public LongSupplier sneaky() { return build(); }
    }

    public static final class LongUnaryOperatorBuilder extends BaseReturning<Long, LongUnaryOperatorBuilder> {
        private final ThrowingLongUnaryOperator op;
        public LongUnaryOperatorBuilder(ThrowingLongUnaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected LongUnaryOperatorBuilder self() { return this; }
        public LongUnaryOperator build() { return v -> { try { return op.applyAsLong(v); } catch (Throwable e) { return handle(e); } }; }
        public LongUnaryOperator sneaky() { return build(); }
    }

    public static final class LongBinaryOperatorBuilder extends BaseReturning<Long, LongBinaryOperatorBuilder> {
        private final ThrowingLongBinaryOperator op;
        public LongBinaryOperatorBuilder(ThrowingLongBinaryOperator op) { this.op = Objects.requireNonNull(op); }
        @Override protected LongBinaryOperatorBuilder self() { return this; }
        public LongBinaryOperator build() { return (a,b) -> { try { return op.applyAsLong(a,b); } catch (Throwable e) { return handle(e); } }; }
        public LongBinaryOperator sneaky() { return build(); }
    }
}
