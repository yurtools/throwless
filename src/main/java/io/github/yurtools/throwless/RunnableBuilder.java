package io.github.yurtools.throwless;

import java.util.Objects;
import io.github.yurtools.throwless.Throwing.ThrowingRunnable;

public final class RunnableBuilder extends BaseVoid<RunnableBuilder> {
    private final ThrowingRunnable r;
    RunnableBuilder(ThrowingRunnable r) { this.r = java.util.Objects.requireNonNull(r); }
    @Override protected RunnableBuilder self() { return this; }
    public Runnable build() { return () -> { try { r.run(); } catch (Throwable e) { handle(e); } }; }
    public Runnable sneaky() { return build(); }
}
