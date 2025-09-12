package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.Consumer;
import io.github.yurtools.throwless.Throwing.ThrowingConsumer;

public final class ConsumerBuilder<T> extends BaseVoid<ConsumerBuilder<T>> {
    private final ThrowingConsumer<T> c;
    ConsumerBuilder(ThrowingConsumer<T> c) { this.c = Objects.requireNonNull(c); }
    @Override protected ConsumerBuilder<T> self() { return this; }
    public Consumer<T> build() { return t -> { try { c.accept(t); } catch (Throwable e) { handle(e); } }; }
    public Consumer<T> sneaky() { return build(); }
}
