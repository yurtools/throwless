package io.github.yurtools.throwless;

import java.util.function.Consumer;
import java.util.function.Function;

public interface ExceptionFlowReturning<R> {
    ExceptionFlowReturning<R> execute(Consumer<? super Throwable> action);
    <X extends Throwable> ExceptionFlowReturning<R> map(Class<X> type, Function<? super X, ? extends R> fn);
    ExceptionFlowReturning<R> map(Function<? super Throwable, ? extends R> fn, Class<? extends Throwable>... types);
    ExceptionFlowReturning<R> use(R fallback);
    ExceptionFlowReturning<R> wrap(Function<? super Throwable, ? extends Throwable> wrapper);
}
