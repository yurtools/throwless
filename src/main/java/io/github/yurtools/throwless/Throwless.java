package io.github.yurtools.throwless;

import io.github.yurtools.throwless.base.BaseReturning;
import io.github.yurtools.throwless.base.BaseVoid;

import java.util.function.Supplier;

public class Throwless {
    public static <R> BaseReturning<R> value(BaseReturning.ThrowingSupplier<R> r){
        return new BaseReturning<>(r);
    }

    public static BaseVoid run(BaseVoid.ThrowingRunner r){
        return new BaseVoid(r);
    }


}
