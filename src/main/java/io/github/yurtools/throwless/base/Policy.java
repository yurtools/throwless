package io.github.yurtools.throwless.base;

import java.util.function.Consumer;
import java.util.function.Function;

public interface Policy<R, EXEC, TARGET, SELF extends Policy<R, EXEC, TARGET, SELF>> {
    TARGET prepare();

    /**
     * Executed in case of any unrecoverable exception, befoe any other exception handling.
     * Exceptions covered by recover function are not handled
     * All the same parameters as to the original call are passed in. good opportunity to log the parameters
     * @param alt
     * @return
     */
    SELF beforeCatch(EXEC alt);

    /**
     * Allows wrapping any exception into some other exception type
     * applied before throwing, in case an  exception was not covered by other methods
     * @param wrapper
     * @return
     */
    SELF mapException(Function<? super Throwable, ? extends Throwable> wrapper);

    /**
     * Same as finally in java, executed regrdless exception happened or not
     * @param alt
     * @return
     */
    SELF doFinally(EXEC alt);

    /**
     * Provides a function that is going to be executed with the same parameters
     * @param fn
     * @param types
     * @return
     */
    SELF recover(EXEC fn, Class<? extends Throwable>... types);

    /**
     * Provides exception handling. Exception is going to be rethrown as is, unless mapException is set
     * @param handler
     * @param types
     * @return
     */
    SELF catchException(Consumer<? super Throwable> handler, Class<? extends Throwable>... types);
}
