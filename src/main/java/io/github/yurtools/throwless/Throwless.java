package io.github.yurtools.throwless;

import io.github.yurtools.throwless.Throwing.*;

public final class Throwless {
    private Throwless() {}

    public static <T,R> FunctionBuilder<T,R> function(ThrowingFunction<T,R> f) { return new FunctionBuilder<>(f); }
    public static <T,U,R> BiFunctionBuilder<T,U,R> biFunction(ThrowingBiFunction<T,U,R> f) { return new BiFunctionBuilder<>(f); }
    public static <T> UnaryOperatorBuilder<T> unaryOperator(ThrowingUnaryOperator<T> op) { return new UnaryOperatorBuilder<>(op); }
    public static <T> BinaryOperatorBuilder<T> binaryOperator(ThrowingBinaryOperator<T> op) { return new BinaryOperatorBuilder<>(op); }
    public static <R> SupplierBuilder<R> supplier(ThrowingSupplier<R> s) { return new SupplierBuilder<>(s); }
    public static <T> PredicateBuilder<T> predicate(ThrowingPredicate<T> p) { return new PredicateBuilder<>(p); }
    public static <T,U> BiPredicateBuilder<T,U> biPredicate(ThrowingBiPredicate<T,U> p) { return new BiPredicateBuilder<>(p); }
    public static <T> ConsumerBuilder<T> consumer(ThrowingConsumer<T> c) { return new ConsumerBuilder<>(c); }
    public static <T,U> BiConsumerBuilder<T,U> biConsumer(ThrowingBiConsumer<T,U> c) { return new BiConsumerBuilder<>(c); }
    public static RunnableBuilder runnable(ThrowingRunnable r) { return new RunnableBuilder(r); }
    public static <T> ComparatorBuilder<T> comparator(ThrowingComparator<T> c) { return new ComparatorBuilder<>(c); }
}
