package io.github.yurtools.throwless.base;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

abstract class BasePolicy<R,EXEC, TARGET, SELF extends BasePolicy<R,EXEC, TARGET, SELF>> implements Policy<R, EXEC, TARGET, SELF> {

    private final EXEC exec;
    private Consumer<? super Throwable> beforeCatch = null;
    private Runnable onCompletion = null;
    private final Map<Class<? extends Throwable>, EXEC> alternatives = new HashMap<>();

    private Function<? super Throwable, ? extends Throwable> wrapper;
    private final List<Map.Entry<Class<? extends Throwable>, Consumer<? super Throwable>>> handlers = new ArrayList<>();

    protected BasePolicy(EXEC exec){
        this.exec = exec;
    }

    protected EXEC getExec(){
        return exec;
    }

    protected SELF self(){
        return (SELF) this;
    };

    @Override
    public SELF beforeCatch(Consumer<? super Throwable> alt) {
        this.beforeCatch = alt;
        return self();
    }

    @SafeVarargs
    @Override
    public final SELF recover(EXEC alt, Class<? extends Throwable>... types) {
        if (types == null || types.length == 0) alternatives.put(Throwable.class, Objects.requireNonNull(alt));
        else for (var c : types) alternatives.put(c, alt);
        return self();
    }

    @Override
    public SELF onFinally(Runnable alt) {
        this.onCompletion = alt;
        return self();
    }

    @SafeVarargs
    public final SELF catchException(Consumer<? super Throwable> c, Class<? extends Throwable>... types) {
        if (types == null || types.length == 0)
            handlers.add(Map.entry(Throwable.class, Objects.requireNonNull(c)));
        else for (var t : types) handlers.add(Map.entry(t, Objects.requireNonNull(c)));
        return self();

    }

    @Override
    public final SELF mapException(Function<? super Throwable, ? extends Throwable> wrapper) {
        this.wrapper = Objects.requireNonNull(wrapper);
        return self();
    }

    @FunctionalInterface protected interface Attempt<F, X> { X call(F f) throws Throwable; }

    @FunctionalInterface protected interface Around<F> { <X> X call(Attempt<F, X> attempt); }

    protected R getCallAttempt(Attempt<EXEC, R> attempt) {
        Around<EXEC> around = around(exec, alternatives, beforeCatch,onCompletion);
        return around.call(attempt);
    }

    protected final <F> Around<F> around(F primary, Map<Class<? extends Throwable>, F> recoveries, Consumer<? super Throwable> beforeException, Runnable doFinally) {
        Objects.requireNonNull(primary);
        final Map<Class<? extends Throwable>, F> alts = (recoveries == null) ? Map.of() : Map.copyOf(recoveries);
        return new Around<>() {
            @Override public <X> X call(Attempt<F, X> attempt) {
                try{
                    try {
                        return attempt.call(primary);
                    } catch (Throwable e) {
                        if(beforeException != null){
                            try {beforeException.accept(e);}catch (Throwable t) {
                                handle(t);
                            }
                        }

                        F alt = bestAlternative(alts, e);
                        if (alt != null) {
                            if(alt != primary){
                                return attempt.call(alt);
                            }
                        }
                        throw e;
                    }
                }
                catch(Throwable t){
                    handle(t);
                }
                finally{
                    if(onCompletion != null){
                        try { doFinally.run();}catch (Throwable t) {
                            handle(t);
                        }
                    }
                }
                return null;
            }
        };
    }

    protected <E extends Throwable> void handle(E e){
        Throwable result = e;
        Function<? super Throwable, ? extends R> fn = bestAlternative(typedMapView(), e);
        try{
            if (fn != null) fn.apply(e);
            if(wrapper != null){
                result = wrapper.apply(e);
            }
        }
        catch(Throwable t){
            result = t;
        }
        Sneaky.sneakyThrow(result);
    }

    protected final <A> A bestAlternative(Map<Class<? extends Throwable>, A> map, Throwable e) {
        if (map == null || map.isEmpty() || e == null) return null;
        Class<?> ex = e.getClass();
        int bestDist = Integer.MAX_VALUE;
        A best = null;
        for (Map.Entry<Class<? extends Throwable>, A> entry : map.entrySet()) {
            Class<? extends Throwable> cand = entry.getKey();
            if (!cand.isAssignableFrom(ex)) continue;
            int d = distance(ex, cand);
            if (d < bestDist) { bestDist = d; best = entry.getValue(); if (d == 0) break; }
        }
        return best;
    }
    private static int distance(Class<?> from, Class<?> to) {
        int d = 0;
        for (Class<?> cur = from; cur != null; cur = cur.getSuperclass(), d++) if (cur == to) return d;
        return Integer.MAX_VALUE;
    }

    private Map<Class<? extends Throwable>, Function<? super Throwable, ? extends R>> typedMapView() {
        if (handlers.isEmpty()) return Map.of();
        Map<Class<? extends Throwable>, Function<? super Throwable, ? extends R>> m = new HashMap<>();
        for (var e : handlers) m.put(e.getKey(), t -> {e.getValue().accept(t);return null;});
        return m;
    }

    protected abstract R unit();
    protected abstract TARGET prepare();

}
