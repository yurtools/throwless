package io.github.yurtools.throwless.primitives;

import io.github.yurtools.throwless.*;
import io.github.yurtools.throwless.Throwing.*;
import java.util.Objects;
import java.util.function.*;

public final class ObjConsumersBuilders {
    private ObjConsumersBuilders() {}

    public static final class ObjIntConsumerBuilder<T> extends BaseVoid<ObjIntConsumerBuilder<T>> {
        private final ThrowingObjIntConsumer<T> c;
        public ObjIntConsumerBuilder(ThrowingObjIntConsumer<T> c) { this.c = Objects.requireNonNull(c); }
        @Override protected ObjIntConsumerBuilder<T> self() { return this; }
        public ObjIntConsumer<T> build() { return (t,v) -> { try { c.accept(t,v); } catch (Throwable e) { handle(e); } }; }
        public ObjIntConsumer<T> sneaky() { return build(); }
    }

    public static final class ObjLongConsumerBuilder<T> extends BaseVoid<ObjLongConsumerBuilder<T>> {
        private final ThrowingObjLongConsumer<T> c;
        public ObjLongConsumerBuilder(ThrowingObjLongConsumer<T> c) { this.c = Objects.requireNonNull(c); }
        @Override protected ObjLongConsumerBuilder<T> self() { return this; }
        public ObjLongConsumer<T> build() { return (t,v) -> { try { c.accept(t,v); } catch (Throwable e) { handle(e); } }; }
        public ObjLongConsumer<T> sneaky() { return build(); }
    }

    public static final class ObjDoubleConsumerBuilder<T> extends BaseVoid<ObjDoubleConsumerBuilder<T>> {
        private final ThrowingObjDoubleConsumer<T> c;
        public ObjDoubleConsumerBuilder(ThrowingObjDoubleConsumer<T> c) { this.c = Objects.requireNonNull(c); }
        @Override protected ObjDoubleConsumerBuilder<T> self() { return this; }
        public ObjDoubleConsumer<T> build() { return (t,v) -> { try { c.accept(t,v); } catch (Throwable e) { handle(e); } }; }
        public ObjDoubleConsumer<T> sneaky() { return build(); }
    }
}
