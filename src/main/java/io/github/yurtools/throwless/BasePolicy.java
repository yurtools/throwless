package io.github.yurtools.throwless;

import java.util.*;
import java.util.Map.Entry;
import java.util.function.*;

/** Common exception policy used by both returning and void bases (core). */
abstract class BasePolicy<R, SELF extends BasePolicy<R, SELF>> {
    private final List<Map.Entry<Class<? extends Throwable>, Function<? super Throwable, ? extends R>>> typed = new ArrayList<>();
    private Function<? super Throwable, ? extends R> generic;
    private Consumer<? super Throwable> execute;
    private Function<? super Throwable, ? extends Throwable> wrapper;

    protected final void setExecute(Consumer<? super Throwable> action) {
        Objects.requireNonNull(action);
        if (this.execute != null) throw new IllegalStateException("execute() already set; compose via Consumer#andThen");
        this.execute = action;
    }

    protected final void addTyped(Class<? extends Throwable> type, Function<? super Throwable, ? extends R> fn) {
        Objects.requireNonNull(type); Objects.requireNonNull(fn);
        typed.add(new AbstractMap.SimpleImmutableEntry<>(type, fn));
    }

    protected final void setGeneric(Function<? super Throwable, ? extends R> fn) {
        Objects.requireNonNull(fn);
        if (this.generic != null) throw new IllegalStateException("generic handler already set");
        this.generic = fn;
    }

    protected final void setWrapper(Function<? super Throwable, ? extends Throwable> wrapper) {
        this.wrapper = Objects.requireNonNull(wrapper);
    }

    protected final R handle(Throwable e) {
        if (execute != null) {
            try { execute.accept(e); } catch (Throwable ignored) {}
        }
        Function<? super Throwable, ? extends R> best = bestTyped(e);
        if (best != null) return best.apply(e);
        if (generic != null) return generic.apply(e);
        return orRethrow(e, wrapper);
    }

    private Function<? super Throwable, ? extends R> bestTyped(Throwable e) {
        if (typed.isEmpty()) return null;
        Class<?> ex = e.getClass();
        int bestDist = Integer.MAX_VALUE;
        Function<? super Throwable, ? extends R> bestFn = null;
        for (Entry<Class<? extends Throwable>, Function<? super Throwable, ? extends R>> entry : typed) {
            Class<?> candidate = entry.getKey();
            if (!candidate.isAssignableFrom(ex)) continue;
            int d = distance(ex, candidate);
            if (d < bestDist) {
                bestDist = d;
                bestFn = entry.getValue();
                if (d == 0) break;
            }
        }
        return bestFn;
    }

    private static int distance(Class<?> from, Class<?> to) {
        int d = 0;
        for (Class<?> cur = from; cur != null; cur = cur.getSuperclass(), d++) {
            if (cur == to) return d;
        }
        return Integer.MAX_VALUE;
    }

    protected abstract R orRethrow(Throwable e, Function<? super Throwable, ? extends Throwable> wrapper);
    protected abstract SELF self();
}
