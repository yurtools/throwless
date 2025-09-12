package io.github.yurtools.throwless;

import java.util.function.Function;

public abstract class BaseReturning<R, SELF extends BaseReturning<R, SELF>> extends BasePolicy<R, SELF> {
    private boolean hasFallback;
    private R fallback;

    public final SELF onException(java.util.function.Function<ExceptionFlowReturning<R>, ?> cfg) {
        cfg.apply(new ReturningFlow()); return self();
    }

    public final SELF onExceptionDo(Function<? super Throwable, ? extends R> generic) {
        setGeneric(generic); return self();
    }

    public final SELF onExceptionUse(R fb) { this.fallback = fb; this.hasFallback = true; return self(); }

    public final SELF wrapException(Function<? super Throwable, ? extends Throwable> wrapper) {
        setWrapper(wrapper); return self();
    }

    @Override
    protected final R orRethrow(Throwable e, Function<? super Throwable, ? extends Throwable> wrapper) {
        if (hasFallback) return fallback;
        Throwable out = (wrapper != null) ? wrapper.apply(e) : e;
        return Sneaky.<R,RuntimeException>sneakyThrow(out);
    }

    private final class ReturningFlow implements ExceptionFlowReturning<R> {
        @Override public ExceptionFlowReturning<R> execute(java.util.function.Consumer<? super Throwable> action) { setExecute(action); return this; }
        @Override public <X extends Throwable> ExceptionFlowReturning<R> map(Class<X> type, java.util.function.Function<? super X, ? extends R> fn) { addTyped(type, t -> fn.apply(type.cast(t))); return this; }
        @Override public ExceptionFlowReturning<R> map(java.util.function.Function<? super Throwable, ? extends R> fn, Class<? extends Throwable>... types) {
            if (types == null || types.length == 0) setGeneric(fn); else for (Class<? extends Throwable> c : types) addTyped(c, fn); return this;
        }
        @Override public ExceptionFlowReturning<R> use(R fb) { onExceptionUse(fb); return this; }
        @Override public ExceptionFlowReturning<R> wrap(java.util.function.Function<? super Throwable, ? extends Throwable> w) { setWrapper(w); return this; }
    }
}
