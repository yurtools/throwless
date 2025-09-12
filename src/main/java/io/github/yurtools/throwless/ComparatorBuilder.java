package io.github.yurtools.throwless;

import java.util.Comparator;
import java.util.Objects;
import io.github.yurtools.throwless.Throwing.ThrowingComparator;

public final class ComparatorBuilder<T> extends BaseReturning<Integer, ComparatorBuilder<T>> {
    private final ThrowingComparator<T> cmp;
    ComparatorBuilder(ThrowingComparator<T> cmp) { this.cmp = Objects.requireNonNull(cmp); }
    @Override protected ComparatorBuilder<T> self() { return this; }
    public Comparator<T> build() { return (a,b) -> { try { return cmp.compare(a,b); } catch (Throwable e) { return handle(e); } }; }
    public Comparator<T> sneaky() { return build(); }
}
