package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static io.github.yurtools.throwless.Throwless.run;
import static io.github.yurtools.throwless.Throwless.supply;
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


        TestException ex = assertThrows(TestException.class,()->
                steps.forEach(s -> run(()->{s.getFunction().get(); valid.getAndIncrement();})
                        .recover(recovered::getAndIncrement, NullPointerException.class)
                        .ignore(RuntimeException.class)
                        .beforeCatch(t->exceptions.incrementAndGet())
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
    private interface ThrowingSupier<R,E extends Throwable>{ R get() throws E;}

    private enum Step{
        RuntimeException(()->{throw new RuntimeException();}),
        NullPointerException(()->{throw new NullPointerException();}),
        Exception(()->{throw new Exception();}),
        IOException(()->{throw new IOException();}),
        Normal (()-> 1);

        private final ThrowingSupier<?,?> s;
        <R,E extends Throwable> Step(ThrowingSupier<R, E> s){
            this.s = s;
        }

        <R, E extends RuntimeException> ThrowingSupier<R, E> getFunction(){
            return (ThrowingSupier<R, E>) s;
        }
    }

    @Test
    void testIntegers(){
        List<String> err = new ArrayList<>();

        Stream.of("1","2", String.valueOf(Long.MAX_VALUE),"AAA",null).map(
                s->supply(()->Integer.parseInt(s))
                        .recover(()->{return 0;}, NumberFormatException.class)
                        .beforeCatch(e->err.add(s))
                        .build()
        ).forEach(System.out::println);

        err.forEach(System.out::println);


    }


}
