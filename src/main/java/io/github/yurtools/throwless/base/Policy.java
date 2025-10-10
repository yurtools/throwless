package io.github.yurtools.throwless.base;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Defines common DSL definitions for functional inteface handling
 *
 * @param <R> return types
 * @param <EXEC> Functional interface used by the framework
 * @param <TARGET> Functional interface expected by the user
 * @param <SELF> Type of the implementing class
 */
public interface Policy<R, EXEC, TARGET, SELF extends Policy<R, EXEC, TARGET, SELF>> {
    /**
     * Executed before any other exception handling.
     * Including the once covered by recover function
     * All the same parameters as to the original call are passed in. good opportunity to log the parameters
     * @param alt  expected to be an implementation of some functional interface
     * @return builder
     */
    SELF beforeCatch(Consumer<? super Throwable> alt);

    /**
     * Allows wrapping any exception into some other exception type
     * applied before throwing, in case an  exception was not covered by other methods
     * @param wrapper - function that wraps one exception into another
     * @return builder
     */
    SELF mapException(Function<? super Throwable, ? extends Throwable> wrapper);

    /**
     * Same as finally in java, executed regrdless exception happened or not
     * @param alt implementation of some functional interface
     * @return builder
     */
    SELF onFinally(Runnable alt);

    /**
     * Provides a function that is going to be executed with the same parameters
     * @param fn implementation of some functional interface
     * @param types exceptions types covered
     * @return builder
     */
    SELF recover(EXEC fn, Class<? extends Throwable>... types);

    /**
     * Provides exception handling. Exception is going to be rethrown as is, unless mapException is set
     * @param handler consumer handling an exception
     * @param types types of exceptions this consumer executed on
     * @return
     */
    SELF catchException(Consumer<? super Throwable> handler, Class<? extends Throwable>... types);
}
