package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.BiPredicate;
import io.github.yurtools.throwless.Throwing.ThrowingBiPredicate;

public final class BiPredicateBuilder<T,U> extends BaseReturning<Boolean, BiPredicateBuilder<T,U>> {
    private final ThrowingBiPredicate<T,U> p;
    BiPredicateBuilder(ThrowingBiPredicate<T,U> p) { this.p = Objects.requireNonNull(p); }
    @Override protected BiPredicateBuilder<T,U> self() { return this; }
    public BiPredicate<T,U> build() { return (t,u) -> { try { return p.test(t,u); } catch (Throwable e) { return handle(e); } }; }
    public BiPredicate<T,U> sneaky() { return build(); }
}
