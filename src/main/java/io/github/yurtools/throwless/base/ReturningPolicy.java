package io.github.yurtools.throwless.base;

import java.util.function.Consumer;
import java.util.function.Function;

public interface ReturningPolicy<R, EXEC, TARGET, SELF extends ReturningPolicy<R, EXEC, TARGET, SELF>> extends Policy<R, EXEC, TARGET, SELF> {

}
