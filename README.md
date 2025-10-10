# Throwless

Fluent, lightweight helpers to run **throwing lambdas** where JDK functional interfaces are expected — with explicit policies for **recovery**, **observation**, **wrapping**, and **finally**.

Works seamlessly in `Stream`/`Optional`/executors/`CompletableFuture`, `Runnable`/`Callable`, comparators, predicates, and primitive streams.

---

## Why

JDK `Function`/`Supplier`/`Runnable` don’t allow checked exceptions. The result is noisy `try/catch` inside lambdas or ad‑hoc wrappers. **Throwless** provides a tiny, composable DSL to express failure policy **at the call site**.

```java
var xs = Stream.of("1","x","3","")
    .map(s ->
        Throwless.supply(() -> Integer.parseInt(s))
                 .recover(() -> -1, NumberFormatException.class) // fallback
                 .catchException(Throwable::printStackTrace)     // observe
                 .build()
    )
    .toList();
// [1, -1, 3, -1]
```

---

## Coordinates

```xml
<!-- Maven (placeholder until published) -->
<dependency>
  <groupId>io.github.yurtools</groupId>
  <artifactId>throwless</artifactId>
  <version>0.1.0</version>
</dependency>
```
```kts
// Gradle (Kotlin DSL)
implementation("io.github.yurtools:throwless:0.1.0")
```
Java 8+.

---

## Core API

Two entry points:

- **Value mode** — return a value:
  ```java
  R r = Throwless.supply(() -> compute())   // `ThrowingSupplier<R>`
                 .recover(() -> fallback, IOException.class)
                 .catchException(log::warn)               // typed or untyped
                 .mapException(t -> new MyWrap(t))        // only for UNHANDLED exceptions
                 .beforeCatch(() -> audit("about to throw")) // runs on any exception (handled or not)
                 .doFinally(() -> span.end())             // always
                 .build();                                // executes
  ```

- **Void mode** — perform side effects:
  ```java
  Throwless.run(() -> doIo())               // `ThrowingRunner` (void)
           .ignore(IOException.class)       // swallow specific exceptions
           .catchException(log::warn)       // typed or untyped
           .beforeCatch(() -> counter.incrementAndGet())
           .doFinally(timer::stop)
           .build();                        // executes
  ```

### Method reference

| Method | Value mode | Void mode | Effect                                                                                                                                           |
|---|---|---|--------------------------------------------------------------------------------------------------------------------------------------------------|
| `beforeCatch(EXEC)` | ✅ | ✅ | Runs when an exception occurs **including those that will be recovered/ignored**. Use for parameter logging/metrics.                             |
| `recover(EXEC, Class... types)` | ✅ (fallback supplier) | ✅ (no-op action; or use `ignore`) | Handles matching exceptions and **prevents propagation**.                                                                                        |
| `ignore(Class... types)` | — | ✅ | Swallow matching exceptions (alias for `recover` in void mode).                                                                                  |
| `catchException(Consumer<? super Throwable>, Class... types)` | ✅ | ✅ | Observe exceptions (typed or all). Exception is rethrown after handling.                                                                         |
| `mapException(Function<Throwable, Throwable>)` | ✅ | ✅ | Replace the exception **only if it would propagate** (i.e., after no recovery matched). Recovery matching is done on the **original** exception. |
| `doFinally(EXEC)` | ✅ | ✅ | Always runs (success, recovered, or unhandled).                                                                                                  |
| `build()` | ✅ returns `R` | ✅ returns `void` | Executes the policy.                                                                                                                             |

> `EXEC` is `Supplier<R>` in value mode and `Runnable` in void mode.

---

## Interop Examples

### Streams

**Map with fallback:**
```java
List<Integer> ints = Stream.of("1","x","3","")
    .map(s -> Throwless.supply(() -> Integer.parseInt(s))
                        .recover(() -> -1, NumberFormatException.class)
                        .catchException(Throwable::printStackTrace)
                        .build())
    .toList();
```

**Keep on predicate error:**
```java
var xs = new ArrayList<>(List.of("ok","err","fine"));
Predicate<String> p = s -> Throwless.supply(() -> {
                                if ("err".equals(s)) throw new IOException();
                                return s.length() <= 2;
                            })
                            .recover(() -> false, IOException.class) // error ⇒ keep
                            .catchException(Throwable::printStackTrace)
                            .build();
xs.removeIf(p); // ["err","fine"]
```

**Comparator with throwing key extractor:**
```java
Function<String,Integer> key = s -> Throwless.supply(() -> {
                                    if ("boom".equals(s)) throw new IOException();
                                    return s.length();
                                })
                                .recover(() -> Integer.MAX_VALUE, IOException.class)
                                .catchException(Throwable::printStackTrace)
                                .build();
xs.sort(Comparator.comparing(key));
```

**Primitive stream with arithmetic recovery:**
```java
int[] out = IntStream.of(10,0,5)
    .map(x -> Throwless.supply(() -> 100 / x)
                        .recover(() -> -1, ArithmeticException.class)
                        .build())
    .toArray(); // [10, -1, 20]
```

### Optionals

```java
String v = Optional.<String>empty().orElseGet(
    () -> Throwless.supply(() -> { throw new IOException(); })
                   .recover(() -> "ok", IOException.class)
                   .build()
);
```

### Executors & Futures

**Runnable in a thread:**
```java
Runnable r = () -> Throwless.run(() -> {
                        // body
                        throw new IOException("boom");
                    })
                    .ignore(IOException.class)         // or .recover(IOException.class)
                    .catchException(Throwable::printStackTrace)
                    .doFinally(() -> metrics.inc("runnable.done"))
                    .build();
new Thread(r).start();
```

**Callable with fallback:**
```java
Callable<String> c = () -> Throwless.supply(() -> risky())
                                   .recover(() -> "fallback", IOException.class)
                                   .build();
String got = Executors.newSingleThreadExecutor().submit(c).get();
```

**CompletableFuture supplier:**
```java
CompletableFuture<Integer> cf = CompletableFuture.supplyAsync(
    () -> Throwless.supply(this::compute).recover(() -> -1, SomeChecked.class).build()
);
```

---

## Semantics

**Event matrix**

| Outcome | Exception? | beforeCatch | recover/ignore | catchException | mapException | doFinally |
|---|---|---|---|---|---|---|
| Success | No | — | — | — | — | ✅ |
| Recovered | Yes | ✅ | ✅ |  —  | — (not used) | ✅ |
| Unhandled | Yes | ✅ | — | ✅ (typed or untyped) | ✅ (wraps before throw) | ✅ |

Notes:
-  Sneaky rethrow of unhandled exceptions. Any exception that isn’t handled by recover(...)/ignore(...) is rethrown using a sneaky throw (no throws clause required). This preserves the original stack trace and lets you mapException(...) to a checked type if you want stronger typing for callers. Because the rethrow is sneaky, callers outside the lambda can still catch that checked exception normally—even though the functional signature doesn’t declare it. Note that mapException(...) runs only for unhandled exceptions and does not affect which recover(...) rules match.
- `beforeCatch` fires for **any** exception, including ones that will be recovered.
- `mapException` only affects **unhandled** exceptions; it does not change recovery matching.
- `catchException` can be typed: `catchException(handler, IOException.class, TimeoutException.class)`.

---

## Performance & Thread-safety

- Builders are not thread-safe; keep them inside the lambdas that use them.
- Overhead is minimal (a thin try/catch with small maps for handlers).

---

## License

MIT.
