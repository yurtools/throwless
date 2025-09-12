package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.BiConsumer;
import io.github.yurtools.throwless.Throwing.ThrowingBiConsumer;

public final class BiConsumerBuilder<T,U> extends BaseVoid<BiConsumerBuilder<T,U>> {
    private final ThrowingBiConsumer<T,U> c;
    BiConsumerBuilder(ThrowingBiConsumer<T,U> c) { this.c = Objects.requireNonNull(c); }
    @Override protected BiConsumerBuilder<T,U> self() { return this; }
    public BiConsumer<T,U> build() { return (t,u) -> { try { c.accept(t,u); } catch (Throwable e) { handle(e); } }; }
    public BiConsumer<T,U> sneaky() { return build(); }
}
