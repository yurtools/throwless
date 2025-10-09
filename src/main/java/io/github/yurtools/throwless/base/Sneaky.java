package io.github.yurtools.throwless.base;
final class Sneaky {
    private Sneaky() {}
    @SuppressWarnings("unchecked")
    static <R, E extends Throwable> R sneakyThrow(Throwable t) throws E { throw (E) t; }
}
