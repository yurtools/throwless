package io.github.yurtools.throwless.primitives;

import io.github.yurtools.throwless.*;
import io.github.yurtools.throwless.Throwing.*;
import java.util.Objects;
import java.util.function.*;

public final class ToNumberFunctionBuilders {
    private ToNumberFunctionBuilders() {}

    public static final class ToIntFunctionBuilder<T> extends BaseReturning<Integer, ToIntFunctionBuilder<T>> {
        private final ThrowingToIntFunction<T> f;
        public ToIntFunctionBuilder(ThrowingToIntFunction<T> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToIntFunctionBuilder<T> self() { return this; }
        public ToIntFunction<T> build() { return t -> { try { return f.applyAsInt(t); } catch (Throwable e) { return handle(e); } }; }
        public ToIntFunction<T> sneaky() { return build(); }
    }

    public static final class ToLongFunctionBuilder<T> extends BaseReturning<Long, ToLongFunctionBuilder<T>> {
        private final ThrowingToLongFunction<T> f;
        public ToLongFunctionBuilder(ThrowingToLongFunction<T> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToLongFunctionBuilder<T> self() { return this; }
        public ToLongFunction<T> build() { return t -> { try { return f.applyAsLong(t); } catch (Throwable e) { return handle(e); } }; }
        public ToLongFunction<T> sneaky() { return build(); }
    }

    public static final class ToDoubleFunctionBuilder<T> extends BaseReturning<Double, ToDoubleFunctionBuilder<T>> {
        private final ThrowingToDoubleFunction<T> f;
        public ToDoubleFunctionBuilder(ThrowingToDoubleFunction<T> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToDoubleFunctionBuilder<T> self() { return this; }
        public ToDoubleFunction<T> build() { return t -> { try { return f.applyAsDouble(t); } catch (Throwable e) { return handle(e); } }; }
        public ToDoubleFunction<T> sneaky() { return build(); }
    }

    public static final class ToIntBiFunctionBuilder<T,U> extends BaseReturning<Integer, ToIntBiFunctionBuilder<T,U>> {
        private final ThrowingToIntBiFunction<T,U> f;
        public ToIntBiFunctionBuilder(ThrowingToIntBiFunction<T,U> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToIntBiFunctionBuilder<T,U> self() { return this; }
        public ToIntBiFunction<T,U> build() { return (t,u) -> { try { return f.applyAsInt(t,u); } catch (Throwable e) { return handle(e); } }; }
        public ToIntBiFunction<T,U> sneaky() { return build(); }
    }

    public static final class ToLongBiFunctionBuilder<T,U> extends BaseReturning<Long, ToLongBiFunctionBuilder<T,U>> {
        private final ThrowingToLongBiFunction<T,U> f;
        public ToLongBiFunctionBuilder(ThrowingToLongBiFunction<T,U> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToLongBiFunctionBuilder<T,U> self() { return this; }
        public ToLongBiFunction<T,U> build() { return (t,u) -> { try { return f.applyAsLong(t,u); } catch (Throwable e) { return handle(e); } }; }
        public ToLongBiFunction<T,U> sneaky() { return build(); }
    }

    public static final class ToDoubleBiFunctionBuilder<T,U> extends BaseReturning<Double, ToDoubleBiFunctionBuilder<T,U>> {
        private final ThrowingToDoubleBiFunction<T,U> f;
        public ToDoubleBiFunctionBuilder(ThrowingToDoubleBiFunction<T,U> f) { this.f = Objects.requireNonNull(f); }
        @Override protected ToDoubleBiFunctionBuilder<T,U> self() { return this; }
        public ToDoubleBiFunction<T,U> build() { return (t,u) -> { try { return f.applyAsDouble(t,u); } catch (Throwable e) { return handle(e); } }; }
        public ToDoubleBiFunction<T,U> sneaky() { return build(); }
    }
}
