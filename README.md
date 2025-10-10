# Throwless

Fluent, lightweight helpers to run **throwing lambdas** where JDK functional interfaces are expected — with explicit policies for **recovery**, **observation**, **wrapping**, and **finally**.

Works seamlessly in `Stream`/`Optional`/executors/`CompletableFuture`, `Runnable`/`Callable`, comparators, predicates, and primitive streams.

---

## Why

JDK `Function`/`Supplier`/`Runnable` don’t allow checked exceptions. Nor it allows you to handle it outside of lambda code. The result is noisy `try/catch` inside lambdas or ad‑hoc wrappers. **Throwless** provides a tiny, composable DSL to express failure policy **at the call site**.

Simple example:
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
  <version>0.1.2</version>
</dependency>
```
```kts
// Gradle (Kotlin DSL)
implementation("io.github.yurtools:throwless:0.1.2")
```
---

# Benefits

Let's say we need to go through a file name list and create a map with file sizes. We will put -1 for non-existing files and -2 for the files with invalid name. And other exceptions we just rethrow.

Here is what a plain try/catch  implementation looks like:
  ```java
Map<String, Long> collect = files.stream().collect(Collectors.toMap(
    s -> s,
    s -> {
        try {
            return Files.size(Paths.get(s));
        } catch (NoSuchFileException e) {
            exceptions.set(true);
            missingFiles.add(s);
            return -1L; // missing
        } catch (InvalidPathException e) {
            exceptions.set(true);
            badFileName.add(s);
            return -2L; // bad name
        } catch (Exception e) {
            exceptions.set(true);
            throw new RuntimeException(e); // propagate as unchecked
        } finally {
            handledFiles.incrementAndGet();
        }
    }
));

  ```

This is the implementation using Throwless:
  ```java
Map<String, Long> collect = files.stream().collect(Collectors.toMap(
        s -> s,
        s -> supply(() -> Files.size(Paths.get(s)))
                .recover(() -> { missingFiles.add(s);  return -1L; }, NoSuchFileException.class)
                .recover(() -> { badFileName.add(s);   return -2L; }, InvalidPathException.class)
                .beforeCatch(t -> exceptions.set(true))     // observe any exception
                .mapException(RuntimeException::new)        // propagate others as unchecked
                .onFinally(handledFiles::incrementAndGet)   // always
                .build()
));
  ```

Also throwless would allow you to use a checked exception and handle it outside of lambda code:

  ```java
public static class ApplicationException extends Exception {
    public ApplicationException(Throwable e) { super(e); }
}

public Map<String, Long> readAll() throws ApplicationException {
    return files.stream().collect(Collectors.toMap(
            s -> s,
            s -> supply(() -> Files.size(Paths.get(s)))
                    .recover(() -> { missingFiles.add(s);  return -1L; }, NoSuchFileException.class)
                    .recover(() -> { badFileName.add(s);   return -2L; }, InvalidPathException.class)
                    .beforeCatch(t -> exceptions.set(true))
                    .mapException(ApplicationException::new)       
                    .onFinally(handledFiles::incrementAndGet)
                    .build()
    ));
}

// Elsewhere:
try {
    var m = readAll();
} catch (ApplicationException e) {
    //handle exception
}

  ```


---

## Core API

Two entry points:

- **Value mode** — return a value:
  ```java
  R r = Throwless.supply(() -> compute())   // `ThrowingSupplier<R>`
                 .recover(() -> fallback, IOException.class) //typed or untiped exception
                 .catchException(log::warn)               // typed or untyped
                 .mapException(t -> new MyWrap(t))        // only for UNHANDLED exceptions
                 .beforeCatch(t -> audit("about to throw")) // runs on any exception (handled or not)
                 .doFinally(() -> span.end())             // always
                 .build();                                // executes
  ```

- **Void mode** — perform side effects:
  ```java
  Throwless.run(() -> doIo())               // `ThrowingRunner` (void)
           .ignore(IOException.class)       // swallow specific exceptions
           .catchException(log::warn)       // typed or untyped
           .beforeCatch(t -> counter.incrementAndGet())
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
