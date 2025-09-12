# Usage & Semantics

This document covers **all** supported functional interfaces (core + primitives) and the exception DSL.

---

## Factories

Create a builder for the corresponding JDK interface:

### Reference-typed
```java
function(ThrowingFunction<T,R>)              // -> Function<T,R>
biFunction(ThrowingBiFunction<T,U,R>)        // -> BiFunction<T,U,R>
supplier(ThrowingSupplier<R>)                // -> Supplier<R>
predicate(ThrowingPredicate<T>)              // -> Predicate<T>
consumer(ThrowingConsumer<T>)                // -> Consumer<T>
biConsumer(ThrowingBiConsumer<T,U>)          // -> BiConsumer<T,U>
unaryOperator(ThrowingUnaryOperator<T>)      // -> UnaryOperator<T>
binaryOperator(ThrowingBinaryOperator<T>)    // -> BinaryOperator<T>
runnable(ThrowingRunnable)                   // -> Runnable
comparator(ThrowingComparator<T>)            // -> Comparator<T>
```

### Reference → primitive outputs
```java
toIntFunction(ThrowingToIntFunction<T>)              // -> ToIntFunction<T>
toLongFunction(ThrowingToLongFunction<T>)            // -> ToLongFunction<T>
toDoubleFunction(ThrowingToDoubleFunction<T>)        // -> ToDoubleFunction<T>
toIntBiFunction(ThrowingToIntBiFunction<T,U>)        // -> ToIntBiFunction<T,U>
toLongBiFunction(ThrowingToLongBiFunction<T,U>)      // -> ToLongBiFunction<T,U>
toDoubleBiFunction(ThrowingToDoubleBiFunction<T,U>)  // -> ToDoubleBiFunction<T,U>
```

### Primitive inputs
```java
// Int family
IntBuilders.IntFunctionBuilder<R>        // -> IntFunction<R>
IntBuilders.IntConsumerBuilder           // -> IntConsumer
IntBuilders.IntPredicateBuilder          // -> IntPredicate
IntBuilders.IntSupplierBuilder           // -> IntSupplier
IntBuilders.IntUnaryOperatorBuilder      // -> IntUnaryOperator
IntBuilders.IntBinaryOperatorBuilder     // -> IntBinaryOperator

// Long family
LongBuilders.LongFunctionBuilder<R>      // -> LongFunction<R>
LongBuilders.LongConsumerBuilder         // -> LongConsumer
LongBuilders.LongPredicateBuilder        // -> LongPredicate
LongBuilders.LongSupplierBuilder         // -> LongSupplier
LongBuilders.LongUnaryOperatorBuilder    // -> LongUnaryOperator
LongBuilders.LongBinaryOperatorBuilder   // -> LongBinaryOperator

// Double family
DoubleBuilders.DoubleFunctionBuilder<R>  // -> DoubleFunction<R>
DoubleBuilders.DoubleConsumerBuilder     // -> DoubleConsumer
DoubleBuilders.DoublePredicateBuilder    // -> DoublePredicate
DoubleBuilders.DoubleSupplierBuilder     // -> DoubleSupplier
DoubleBuilders.DoubleUnaryOperatorBuilder// -> DoubleUnaryOperator
DoubleBuilders.DoubleBinaryOperatorBuilder// -> DoubleBinaryOperator

// ObjXConsumers
ObjConsumersBuilders.ObjIntConsumerBuilder<T>   // -> ObjIntConsumer<T>
ObjConsumersBuilders.ObjLongConsumerBuilder<T>  // -> ObjLongConsumer<T>
ObjConsumersBuilders.ObjDoubleConsumerBuilder<T>// -> ObjDoubleConsumer<T>
```

> Primitive builders live in `io.github.yurtools.throwless.primitives`.

---

## Exception DSL

Open it with `.onException(cfg -> cfg …)`.

### Global hook (both families)

- `execute(Consumer<Throwable> action)` — **exactly one** allowed. Runs **first** on any failure.
  - If called twice, an `IllegalStateException` is thrown.
  - Compose multiple actions with `Consumer#andThen` at the call site.

### Returning flows (`Function`, `Supplier`, `Predicate`, `BiFunction`, `Comparator`, operators)

- `map(Class<X>, Function<X,R>)` — typed mapping **X → R**.
- `map(Function<Throwable,R>, Class<?>... types)` —
  - **no types**: generic catch-all mapping (used only if no typed mapping matched).
  - **with types**: register the same mapping for each listed type.
- `use(R fallback)` — constant fallback if nothing else matched.
- `wrap(Function<Throwable,Throwable>)` — wrap before rethrow (only when unhandled).
- Outside the DSL: `.onException(Function<Throwable,R>)` (generic) and `.onExceptionUse(R)` helpers.
- **Terminal:** `.build()` (or `.sneaky()`, identical).

### Void flows (`Consumer`, `BiConsumer`, `Runnable`, `ObjXConsumers`)

- `handle(Class<X>, Consumer<X>)` — typed handler for side-effects.
- `handle(Consumer<Throwable>, Class<?>... types)` —
  - **no types**: generic catch-all handler (used only if no typed handler matched).
  - **with types**: register the same handler for each listed type.
- `swallow(Class<?>... types)` — swallow selected types (by assignability). **Empty** means swallow **all**.
- `wrap(Function<Throwable,Throwable>)` — wrap before rethrow (ignored if swallowed).
- Outside the DSL: `.onException(Consumer<Throwable>)` (generic) and `.swallow(...)` shortcuts.
- **Terminal:** `.build()` (or `.sneaky()`).

---

## Ordering & Specificity

When the wrapped code throws:

1. **execute** runs (if set).
2. The **most-specific typed** handler/mapping is chosen (shortest superclass distance). Ties → earlier registration wins.
3. If no typed match, the **generic** handler/mapping (configured via empty-vararg `handle/map`) runs.
4. **Void only:** if `swallow(types…)` matches (or empty ⇒ all), the exception is **not** rethrown.
5. Otherwise, the exception is **re-thrown sneakily**; if `wrap(...)` was set, it’s wrapped first.

> “Sneaky rethrow” = throw as unchecked without `throws` in the signature.

---

## Patterns & Examples

### Streams: flatMap with typed recovery
```java
var lines = function(java.nio.file.Files::lines)
  .onException(cfg -> cfg
      .map(java.io.IOException.class, ex -> java.util.stream.Stream.<String>of())
  )
  .sneaky(); // rethrows others

java.util.stream.Stream.of(path1, path2)
    .flatMap(lines)
    .forEach(System.out::println);
```

### ToIntFunction / length with fallback
```java
var safeLen = toIntFunction(String::length)
  .onException(cfg -> cfg.use(0))
  .build();
```

### Primitive input + selective swallow
```java
var writeByte = io.github.yurtools.throwless.primitives.IntBuilders
  .new IntConsumerBuilder(v -> myOut.write(v))
  .onException(cfg -> cfg
      .handle(java.io.InterruptedIOException.class, ex -> Thread.currentThread().interrupt())
      .handle(t -> logger.warn("write failed", t))
      .swallow(java.io.InterruptedIOException.class) // ignore this, rethrow others
  )
  .build();
```

### Runnable: ignore unchecked failures, wrap checked
```java
var task = runnable(() -> mightThrow())
  .onException(cfg -> cfg
      .handle(t -> metrics.increment("job.errors"))      // generic handler
      .swallow(RuntimeException.class)                   // ignore unchecked
      .wrap(ex -> new IllegalStateException("job", ex))  // wrap if still rethrowing
  )
  .build();
```

### Comparator: typed recovery
```java
var cmp = comparator((a, b) -> riskyCompare(a, b))
  .onException(cfg -> cfg
      .map(java.lang.NumberFormatException.class, ex -> 0) // treat as equal
  )
  .sneaky();
```

---

## Design notes & guarantees

- **Single `execute`**: enforced; second registration throws `IllegalStateException`.
- **Deterministic matching**: hierarchy distance; tie-break by registration order.
- **Thread-safety**: builders are not thread-safe; built adapters are as thread-safe as your underlying lambdas.
- **Zero deps**: plain JDK, no annotations/processors.
- **Performance**: the exception path does a small linear scan over registered types; the happy path is a direct call.

---

## Throwing interfaces

All “throwing” counterparts live in `io.github.yurtools.throwless.Throwing` and mirror the JDK set
(reference, primitives, and ref→primitive adapters). Example:

```java
@FunctionalInterface interface ThrowingFunction<T,R> { R apply(T t) throws Exception; }
@FunctionalInterface interface ThrowingToIntFunction<T> { int applyAsInt(T t) throws Exception; }
@FunctionalInterface interface ThrowingIntConsumer { void accept(int v) throws Exception; }
```
