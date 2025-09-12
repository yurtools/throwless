package io.github.yurtools.throwless;

import java.util.Objects;
import java.util.function.Supplier;
import io.github.yurtools.throwless.Throwing.ThrowingSupplier;

public final class SupplierBuilder<R> extends BaseReturning<R, SupplierBuilder<R>> {
    private final ThrowingSupplier<R> s;
    SupplierBuilder(ThrowingSupplier<R> s) { this.s = Objects.requireNonNull(s); }
    @Override protected SupplierBuilder<R> self() { return this; }
    public Supplier<R> build() { return () -> { try { return s.get(); } catch (Throwable e) { return handle(e); } }; }
    public Supplier<R> sneaky() { return build(); }
}
