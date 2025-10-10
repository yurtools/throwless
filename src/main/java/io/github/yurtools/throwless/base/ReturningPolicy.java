package io.github.yurtools.throwless.base;

/**
 * Common DSL for functional interfaces that return value
 *
 * @param <R>
 * @param <EXEC>
 * @param <TARGET>
 * @param <SELF>
 */
public interface ReturningPolicy<R, EXEC, TARGET, SELF extends ReturningPolicy<R, EXEC, TARGET, SELF>> extends Policy<R, EXEC, TARGET, SELF> {

}
