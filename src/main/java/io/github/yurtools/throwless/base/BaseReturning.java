package io.github.yurtools.throwless.base;

import java.util.function.Supplier;

public class BaseReturning<R> extends BasePolicy<R, BaseReturning.ThrowingSupplier<R>, Supplier<R>, BaseReturning<R>> implements ReturningPolicy<R, BaseReturning.ThrowingSupplier<R>, Supplier<R>, BaseReturning<R>> {

    public interface ThrowingSupplier<R>{ R get() throws Exception;}

    public BaseReturning(ThrowingSupplier<R> exec){
        super(exec);
    }

    @Override protected R unit() { return null; }

    @Override
    public Supplier<R> prepare() {
        return () -> {
            Attempt<ThrowingSupplier<R>, R> attempt = ThrowingSupplier::get;
            return getCallAttempt(attempt);
        };
    }

    public R build() {
        return prepare().get();
    }
}
