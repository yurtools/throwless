package io.github.yurtools.throwless.base;

/**
 * Common DSL for functional interfaces with void return type
 *
 * @param <EXEC>
 * @param <TARGET>
 * @param <SELF>
 */
public interface VoidPolicy<EXEC, TARGET, SELF extends VoidPolicy<EXEC, TARGET, SELF>> {
    /**
     * Swallows an exception, either any, if no types specified or only particular
     * @param types  exception types to ignore
     * @return
     */
    SELF ignore(Class<? extends Throwable>... types);
}
