package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ThrowlessInteropTest {

    // ─────────────────────────────────────────────────────────────────────────────
    // Function in Stream.map  → uses value(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void function_recovers_NumberFormatException_and_maps_values() {
        List<Integer> out =
                Stream.of(null, "1", "3", "")
                        .map(s ->
                                Throwless.supply(() -> Integer.parseInt(s))
                                        .beforeCatch(() -> { /* metrics */ return null; })
                                        .recover(() -> -1, NumberFormatException.class)
                                        .catchException(Throwable::printStackTrace)
                                        .build()
                        )
                        .collect(Collectors.toList());

        assertEquals(List.of(-1, 1, 3, -1), out);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Runnable in Thread  → uses run(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void runnable_in_thread_recovered_and_thread_finishes() throws InterruptedException {
        AtomicInteger before = new AtomicInteger();
        AtomicInteger caught  = new AtomicInteger();
        AtomicInteger sideFx  = new AtomicInteger();

        Runnable r = () -> {
            // throw inside, recover (swallow), keep running
            Throwless.run(() -> {
                        sideFx.incrementAndGet();
                        throw new IOException("boom");
                    })
                    .beforeCatch(before::incrementAndGet)     // Runnable hook for run(...)
                    .ignore(IOException.class)                // swallow for Runnable
                    .catchException(e -> caught.incrementAndGet())
                    .build();

            // continues after recovery
            sideFx.incrementAndGet();
        };

        Thread t = new Thread(r, "throwless-test");
        t.start();
        t.join(2000);

        assertFalse(t.isAlive(), "Thread must finish");
        assertEquals(2, sideFx.get(), "Executed before and after recovery");
        assertEquals(1, before.get(), "beforeCatch ran once");
        assertEquals(0, caught.get(), "catchException ran once");
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Callable in ExecutorService  → uses value(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void callable_in_executor_returns_fallback_on_recoverable() throws Exception {
        ExecutorService es = Executors.newSingleThreadExecutor();
        try {
            Callable<String> c = () ->
                    Throwless.supply(() -> { if(true)throw new IOException("nope"); return "";})
                            .beforeCatch(() -> { return null; })
                            .recover(() -> "fallback", IOException.class)
                            .catchException(Throwable::printStackTrace)
                            .build();

            Future<String> f = es.submit(c);
            assertEquals("fallback", f.get(2, TimeUnit.SECONDS));
        } finally {
            es.shutdownNow();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Supplier in Optional.orElseGet  → uses value(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void supplier_in_optional_orElseGet_uses_recovery() {
        String s = Optional.<String>empty()
                .orElseGet(() ->
                        Throwless.supply(() -> {  if(true)throw new IOException(); return "";})
                                .beforeCatch(() -> { /* log */ return null; })
                                .recover(() -> "ok", IOException.class)
                                .catchException(Throwable::printStackTrace)
                                .build()
                );
        assertEquals("ok", s);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Consumer in forEach  → body uses run(...) (void), swallow and continue
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void consumer_forEach_swallow_and_continue() {
        StringBuilder sb = new StringBuilder();
        AtomicInteger errors = new AtomicInteger();

        List<String> in = Arrays.asList("a", null, "b");
        in.forEach(x ->
                Throwless.run(() -> {
                            if (x == null) throw new IOException();
                            sb.append(x);
                        })
                        .ignore(IOException.class)                // swallow for void
                        .catchException(e -> errors.incrementAndGet())
                        .build()
        );

        assertEquals("ab", sb.toString());
        assertEquals(0, errors.get());
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Predicate in removeIf  → uses value(...) (boolean)
    // error → recover to false (keep the element)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void predicate_removeIf_recovers_to_false() {
        List<String> xs = new ArrayList<>(List.of("ok", "err", "fine"));
        AtomicInteger caught = new AtomicInteger();

        Predicate<String> p = s ->
                Throwless.supply(() -> {
                            if ("err".equals(s)) throw new IOException();
                            return s.length() <= 2;
                        })
                        .recover(() -> false, IOException.class)   // on error, do NOT remove
                        .catchException(e -> caught.incrementAndGet())
                        .build();

        xs.removeIf(p);
        assertEquals(List.of("err", "fine"), xs);
        assertEquals(0, caught.get());
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Comparator.comparing with a throwing key extractor  → uses value(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void comparator_sort_with_fallback_key_on_error() {
        List<String> xs = new ArrayList<>(List.of("aa", "b", "ccc", "boom"));

        Function<String, Integer> safeKey = s ->
                Throwless.supply(() -> {
                            if ("boom".equals(s)) throw new IOException();
                            return s.length();
                        })
                        .recover(() -> Integer.MAX_VALUE, IOException.class)
                        .catchException(Throwable::printStackTrace)
                        .build();

        xs.sort(Comparator.comparing(safeKey));
        assertEquals(List.of("b", "aa", "ccc", "boom"), xs);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // IntStream.map with arithmetic exception recovery  → uses value(...)
    // ─────────────────────────────────────────────────────────────────────────────
    @Test
    void intstream_map_recovers_from_ArithmeticException() {
        int[] out = IntStream.of(10, 0, 5)
                .map(x ->
                        Throwless.supply(() -> 100 / x)
                                .recover(() -> -1, ArithmeticException.class)
                                .catchException(Throwable::printStackTrace)
                                .build()
                )
                .toArray();

        assertArrayEquals(new int[]{10, -1, 20}, out);
    }
}
