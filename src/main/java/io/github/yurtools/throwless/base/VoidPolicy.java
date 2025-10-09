package io.github.yurtools.throwless.base;

import java.util.function.Consumer;
import java.util.function.Function;

public interface VoidPolicy<EXEC, TARGET, SELF extends VoidPolicy<EXEC, TARGET, SELF>> {
    /**
     * Swallows an exception, either any, if no types specified or only particular
     * @param types
     * @return
     */
    SELF ignore(Class<? extends Throwable>... types);
}
