package io.github.yurtools.throwless;

import java.util.function.Consumer;
import java.util.function.Function;

public interface ExceptionFlowVoid {
    ExceptionFlowVoid execute(Consumer<? super Throwable> action);
    <X extends Throwable> ExceptionFlowVoid handle(Class<X> type, Consumer<? super X> handler);
    ExceptionFlowVoid handle(Consumer<? super Throwable> action, Class<? extends Throwable>... types);
    ExceptionFlowVoid swallow(Class<? extends Throwable>... types);
    ExceptionFlowVoid wrap(Function<? super Throwable, ? extends Throwable> wrapper);
}
