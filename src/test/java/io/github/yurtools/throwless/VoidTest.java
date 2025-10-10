package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static io.github.yurtools.throwless.Throwless.run;
import static org.junit.jupiter.api.Assertions.*;

public class VoidTest {

    @Test
    void test(){
        List<Step> steps = List.of(
                Step.Normal,
                Step.NullPointerException,
                Step.Normal,
                Step.NullPointerException,
                Step.RuntimeException,
                Step.IOException);

        AtomicInteger valid = new AtomicInteger(0);
        AtomicInteger recovered = new AtomicInteger(0);
        AtomicInteger exceptions = new AtomicInteger(0);
        AtomicInteger doFinally = new AtomicInteger(0);


        TestException ex = assertThrows(TestException.class,()-> steps
                .forEach(s -> run(()->{s.getFunction().apply(s); valid.getAndIncrement();})
                        .recover(recovered::getAndIncrement, NullPointerException.class)
                        .ignore(RuntimeException.class)
                        .beforeCatch(exceptions::incrementAndGet)
                        .onFinally(doFinally::incrementAndGet)
                        .mapException(TestException::new)
                        .build()
                ));

        assertInstanceOf(IOException.class, ex.getCause()); // or assertTrue(ex.getCause() instanceof IOException)

        assertEquals( 2, valid.get());
        assertEquals( 2, recovered.get());
        assertEquals( 4, exceptions.get());
        assertEquals( 6, doFinally.get());

    }

    private static class TestException extends RuntimeException{ TestException(Throwable e){ super(e);}};
    private interface ThrowingFunction<T,R,E extends Throwable>{ R apply(T t) throws E;}

    private enum Step{
        RuntimeException(x->{throw new RuntimeException();}),
        NullPointerException(x->{throw new NullPointerException();}),
        Exception(x->{throw new Exception();}),
        IOException(x->{throw new IOException();}),
        Normal (x-> 1);

        private final ThrowingFunction<?,?,?> s;
        <T,R,E extends Throwable> Step(ThrowingFunction<T,R, E> s){
            this.s = s;
        }

        <T, R, E extends RuntimeException> ThrowingFunction<T,R, E> getFunction(){
            return (ThrowingFunction<T,R, E>) s;
        }
    }


}
