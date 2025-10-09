package io.github.yurtools.throwless.base;

import java.util.function.Function;

/** Throwing functional interfaces used by the Option-B builders. */
public final class Throwing {
    private Throwing() {}

    // Reference returners
    @FunctionalInterface public interface ThrowingFunction<T, R>{ R apply(T t) throws Exception; }
    @FunctionalInterface public interface ThrowingBiFunction<T, U, R> { R apply(T t, U u) throws Exception; }
    @FunctionalInterface public interface ThrowingUnaryOperator<T> extends ThrowingFunction<T, T> {}
    @FunctionalInterface public interface ThrowingBinaryOperator<T> { T apply(T a, T b) throws Exception; }
    @FunctionalInterface public interface ThrowingPredicate<T> { boolean test(T t) throws Exception; }
    @FunctionalInterface public interface ThrowingBiPredicate<T, U> { boolean test(T t, U u) throws Exception; }
    @FunctionalInterface public interface ThrowingComparator<T> { int compare(T a, T b) throws Exception; }
    @FunctionalInterface public interface ThrowingSupplier<R> { R get() throws Exception; }
    @FunctionalInterface public interface ThrowingConsumer<T> { void accept(T t) throws Exception; }
    @FunctionalInterface public interface ThrowingBiConsumer<T, U> { void accept(T t, U u) throws Exception; }
    @FunctionalInterface public interface ThrowingRunnable { void run() throws Exception; }

    // Reference -> primitive
    @FunctionalInterface public interface ThrowingToIntFunction<T> { int applyAsInt(T t) throws Exception; }
    @FunctionalInterface public interface ThrowingToLongFunction<T> { long applyAsLong(T t) throws Exception; }
    @FunctionalInterface public interface ThrowingToDoubleFunction<T> { double applyAsDouble(T t) throws Exception; }

    // Primitive -> reference
    @FunctionalInterface public interface ThrowingIntFunction<R> { R apply(int value) throws Exception; }
    @FunctionalInterface public interface ThrowingLongFunction<R> { R apply(long value) throws Exception; }
    @FunctionalInterface public interface ThrowingDoubleFunction<R> { R apply(double value) throws Exception; }

    // Primitive suppliers
    @FunctionalInterface public interface ThrowingIntSupplier { int getAsInt() throws Exception; }
    @FunctionalInterface public interface ThrowingLongSupplier { long getAsLong() throws Exception; }
    @FunctionalInterface public interface ThrowingDoubleSupplier { double getAsDouble() throws Exception; }
    @FunctionalInterface public interface ThrowingBooleanSupplier { boolean getAsBoolean() throws Exception; }

    // Primitive consumers
    @FunctionalInterface public interface ThrowingIntConsumer { void accept(int value) throws Exception; }
    @FunctionalInterface public interface ThrowingLongConsumer { void accept(long value) throws Exception; }
    @FunctionalInterface public interface ThrowingDoubleConsumer { void accept(double value) throws Exception; }
    @FunctionalInterface public interface ThrowingObjIntConsumer<T> { void accept(T t, int value) throws Exception; }
    @FunctionalInterface public interface ThrowingObjLongConsumer<T> { void accept(T t, long value) throws Exception; }
    @FunctionalInterface public interface ThrowingObjDoubleConsumer<T> { void accept(T t, double value) throws Exception; }

    // Primitive predicates
    @FunctionalInterface public interface ThrowingIntPredicate { boolean test(int value) throws Exception; }
    @FunctionalInterface public interface ThrowingLongPredicate { boolean test(long value) throws Exception; }
    @FunctionalInterface public interface ThrowingDoublePredicate { boolean test(double value) throws Exception; }

    // Primitive operators
    @FunctionalInterface public interface ThrowingIntUnaryOperator { int applyAsInt(int value) throws Exception; }
    @FunctionalInterface public interface ThrowingLongUnaryOperator { long applyAsLong(long value) throws Exception; }
    @FunctionalInterface public interface ThrowingDoubleUnaryOperator { double applyAsDouble(double value) throws Exception; }
    @FunctionalInterface public interface ThrowingIntBinaryOperator { int applyAsInt(int a, int b) throws Exception; }
    @FunctionalInterface public interface ThrowingLongBinaryOperator { long applyAsLong(long a, long b) throws Exception; }
    @FunctionalInterface public interface ThrowingDoubleBinaryOperator { double applyAsDouble(double a, double b) throws Exception; }

    // Bi reference -> primitive (exposed as BiFunction<T,U,Boxed>)
    @FunctionalInterface public interface ThrowingToIntBiFunction<T,U> { int applyAsInt(T t, U u) throws Exception; }
    @FunctionalInterface public interface ThrowingToLongBiFunction<T,U> { long applyAsLong(T t, U u) throws Exception; }
    @FunctionalInterface public interface ThrowingToDoubleBiFunction<T,U> { double applyAsDouble(T t, U u) throws Exception; }
}
