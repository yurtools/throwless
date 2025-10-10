package io.github.yurtools.throwless.base;

/**
 * Utility class to throw unchecked and checked exceptions without requiring declarations and handling
 */
final class Sneaky {
    private Sneaky() {}

    /**
     *
     * @param t  Exception to throw
     */
    @SuppressWarnings("unchecked")
    static <E extends Throwable> void sneakyThrow(Throwable t) throws E { throw (E) t; }
}
