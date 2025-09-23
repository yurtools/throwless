package io.github.yurtools.throwless;

import java.util.*;
import java.util.function.*;

public abstract class BaseVoid<SELF extends BaseVoid<SELF>> extends BasePolicy<BaseVoid.Unit, SELF> {
    enum Unit { INSTANCE }
    private final List<Class<? extends Throwable>> swallowTypes = new ArrayList<>();

    public final SELF execute(Consumer<? super Throwable> action) {
        setExecute(action); return self();
    }

    public final <X extends Throwable> SELF onException(Class<X> type, Consumer<? super X> handler) {
        addTyped(type, t -> { handler.accept(type.cast(t)); return Unit.INSTANCE; }); return self();
    }

    @SafeVarargs
    public final SELF onException(Consumer<? super Throwable> action, Class<? extends Throwable>... types) {
        if (types == null || types.length == 0) setGeneric(t -> { action.accept(t); return Unit.INSTANCE; });
        else for (Class<? extends Throwable> c : types) addTyped(c, t -> { action.accept(t); return Unit.INSTANCE; });
        return self();
    }

    public final SELF onException(Consumer<? super Throwable> generic) {
        setGeneric(t -> { generic.accept(t); return Unit.INSTANCE; }); return self();
    }

    @SafeVarargs 
    public final SELF swallow(Class<? extends Throwable>... types) {
        if (types == null || types.length == 0) swallowTypes.add(Throwable.class); 
        else swallowTypes.addAll(Arrays.asList(types));
        return self();
    }

    public final SELF wrapException(Function<? super Throwable, ? extends Throwable> wrapper) { 
        setWrapper(wrapper); return self(); 
    }

    @Override
    protected final Unit orRethrow(Throwable e, Function<? super Throwable, ? extends Throwable> wrapper) {
        boolean swallowAll = swallowTypes.stream().anyMatch(c -> c == Throwable.class);
        boolean shouldSwallow = swallowAll || swallowTypes.stream().anyMatch(c -> c.isAssignableFrom(e.getClass()));
        if (shouldSwallow) return Unit.INSTANCE;
        Throwable out = (wrapper != null) ? wrapper.apply(e) : e;
        return Sneaky.sneakyThrow(out);
    }
}
