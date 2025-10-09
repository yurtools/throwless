# Throwless

Tiny, zero‑magic helpers that let you pass **throwing lambdas** into places that expect standard JDK functional interfaces — with a fluent DSL for **recovery**, **ignoring**, and **observability**.

> Works great in `Stream`/`Optional`/`CompletableFuture`/executors, plus `Runnable`/`Callable`, predicates, comparators, and primitive streams.

---

## Why Throwless?

Java’s standard functional interfaces don’t allow checked exceptions. People usually work around this by:

- wrapping everything in `try/catch` blocks inside lambdas (noisy), or
- converting to unchecked exceptions (surprising), or
- writing ad‑hoc functional wrappers (inconsistent).

**Throwless** gives you a **clear, composable** way to declare what to do on failure **right where you write the lambda** — recover a value, ignore, log, and move on.

```java
var xs = Stream.of("1", "x", "3", "")
    .map(s ->
        Throwless.value(() -> Integer.parseInt(s))
                 .recover(() -> -1, NumberFormatException.class) // fallback
                 .catchException(Throwable::printStackTrace)     // observe
                 .buildd()
    )
    .toList();
// => [1, -1, 3, -1]
```

---

## Coordinates

```xml
<!-- Maven -->
<dependency>
  <groupId>org.yf.tools.throwless</groupId>
  <artifactId>throwless</artifactId>
  <version>0.1.0</version>
</dependency>
```

```kts
// Gradle (Kotlin DSL)
implementation("org.yf.tools.throwless:throwless:0.1.0")
```

Java 8+ compatible.

> Group/artifact/version are placeholders—update to your published values when ready.

---

## Quick Start

### Value‑returning code

Use `Throwless.value(...)` when your lambda returns a value (e.g., `Function`, `Supplier`, `Predicate`, comparator key extractors).

```java
Function<String, Integer> safeParse = s ->
    Throwless.value(() -> Integer.parseInt(s))
             .recover(() -> -1, NumberFormatException.class)
             .catchException(e -> log.warn("parse failed: {}", s, e))
             .buildd();
```

### Void code

Use `Throwless.run(...)` for void work (e.g., `Runnable`, `Consumer` bodies).

```java
Runnable task =
    () -> Throwless.run(() -> doIoThatMayThrow())
                   .recover(IOException.class)     // swallow specific exceptions
                   .catchException(log::warn)      // observe
                   .buildd();
new Thread(task).start();
```

---

## Core DSL

Both `value(...)` and `run(...)` return a builder exposing the same knobs:

- `beforeCatch(Runnable)` — **runs only for non‑handled exceptions** (see semantics below).
- `recover(Supplier<T> fallback, Class<? extends Throwable>... types)` — **handle** matching exceptions by returning a fallback *value* (value‑mode only).
- `recover(Class<? extends Throwable>... types)` — **handle** matching exceptions by **swallowing** them (void‑mode).
- `ignore(Class<? extends Throwable>... types)` — synonym for `recover(...)` with a no‑op (void‑mode) or `null` fallback (value‑mode), if you expose it.
- `catchException(Consumer<Throwable>)` — observe/log any exception **that occurs** (handled or not).  
- `buildd()` — executes and yields the value (value‑mode) or completes (void‑mode).

### Semantics (contract)

Throwless intentionally separates **observation** from **propagation** and **recovery**:

| Path | Exception? | `beforeCatch` | `recover/ignore` | `catchException` | Result |
|------|------------|---------------|------------------|------------------|--------|
| Success | No | — | — | — | Value/void |
| **Recovered** | Yes (matches a configured `recover/ignore`) | **No** | **Yes** | **Yes** | Fallback/continue |
| **Unhandled** | Yes (no match) | **Yes** | No | **Yes** | Rethrow (wrapped if needed) |

Rationale:
- `catchException` is your **telemetry tap** (fires on *any* exception).  
- `beforeCatch` is a **pre‑throw hook** that runs **only** when the exception is going to propagate (not recovered/ignored).

> If you prefer `beforeCatch` to run *always on error*, add an alias like `onException(...)` and wire it to the same hook; the rest of the DSL stays unchanged.

---

## Interop Examples

- Streams (`map`, `filter`, `forEach`, primitive streams)
- Collections (`removeIf`, `sort(Comparator)`)
- Optional (`orElseGet`)
- Executors (`Thread`, `ExecutorService`, `ScheduledExecutorService`)
- CompletableFuture (`supplyAsync`, `thenApply`, `thenAccept`)
- Comparators (`Comparator.comparing(keyExtractor)`)

See **[USAGE.md](./USAGE.md)** for copy‑paste recipes.

---

## Thread‑safety & performance

- Builders are short‑lived and not thread‑safe; capture them inside the lambda as shown.
- Overhead is a couple of method calls around your try/catch; practically negligible in typical stream/IO scenarios.
- No synchronization on the happy path; matching recovery types uses simple `instanceof` checks.

---

## FAQ

**Why not just throw unchecked?**  
You lose intent and force callers to guess whether an exception was considered normal. Throwless makes the handling **explicit** at the call site.

**Can I chain multiple `recover(...)`?**  
Yes; the first matching one wins. Put more specific exception classes first.

**How do I ensure cleanup?**  
Add your own `try-with-resources` or expose an `always(Runnable)`/`onFinally(Runnable)` hook in the DSL.

---

## License

MIT. See `LICENSE`.
