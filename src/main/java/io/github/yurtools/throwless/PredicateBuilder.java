package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.Predicate;
import io.github.yurtools.throwless.Throwing.ThrowingPredicate;

public final class PredicateBuilder<T> extends BaseReturning<Boolean, PredicateBuilder<T>> {
    private final ThrowingPredicate<T> p;
    PredicateBuilder(ThrowingPredicate<T> p) { this.p = Objects.requireNonNull(p); }
    @Override protected PredicateBuilder<T> self() { return this; }
    public Predicate<T> build() { return t -> { try { return p.test(t); } catch (Throwable e) { return handle(e); } }; }
    public Predicate<T> sneaky() { return build(); }
}
