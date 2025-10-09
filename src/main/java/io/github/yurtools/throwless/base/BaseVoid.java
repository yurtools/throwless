package io.github.yurtools.throwless.base;

public class BaseVoid extends BasePolicy<BaseVoid.Unit, BaseVoid.ThrowingRunner, Runnable, BaseVoid> implements VoidPolicy<BaseVoid.ThrowingRunner, Runnable, BaseVoid> {

    public interface ThrowingRunner{ void run() throws Exception;}


    public enum Unit { INSTANCE }

    public BaseVoid(ThrowingRunner exec){
        super(exec);
    }

    @SafeVarargs
    @Override
    public final BaseVoid ignore(Class<? extends Throwable>... types) {
        recover(()->{}, types);
        return self();
    }

    @Override protected Unit unit() { return Unit.INSTANCE; }

    public Runnable prepare() {
        return () -> {
            Attempt<ThrowingRunner, Unit> attempt = ff -> {
                ff.run(); return unit();
            };
            getCallAttempt(attempt);
        };
    }

    public void build() {
        prepare().run();
    }

}
