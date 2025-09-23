Got it. Here’s a **complete `USAGE.MD` file** in proper Markdown syntax, fully aligned with your current codebase and including a **Before vs After** section for maximum clarity.

---

````markdown
# Throwless – Usage Guide

## Overview

**Throwless** provides a fluent, zero-dependency way to adapt Java’s functional interfaces so they can throw checked exceptions while keeping your stream pipelines, lambdas, and functional code **clean and focused**.

Instead of wrapping lambdas with `try/catch` or throwing `RuntimeException`, Throwless lets you:

- **Wrap** any JDK functional interface (`Function`, `Supplier`, `Runnable`, etc.)
- **Handle exceptions** with a fluent DSL (typed handlers, fallbacks, swallowing, wrapping)
- **Provide alternative behavior** per exception type
- **Preserve performance** on the happy path with minimal overhead

---

## Quick Start

```java
import static io.github.yurtools.throwless.Throwless.*;

var safeFn = function(MyService::riskyCall)
      .onExceptionUse("fallback")
      .sneaky(); // or build()

String result = safeFn.apply("input");
````

---

## Before vs After

```java
// Before: noisy try/catch everywhere
Stream.of("a.txt", "b.txt")
    .map(path -> {
        try { return Files.readString(Path.of(path)); }
        catch (IOException e) { return ""; }
    })
    .forEach(System.out::println);

// After: clean, reusable Throwless adapter
var safeRead = function(path -> Files.readString(Path.of(path)))
      .onExceptionUse("")
      .sneaky();

Stream.of("a.txt", "b.txt")
    .map(safeRead)
    .forEach(System.out::println);
```

---

## Factories

Throwless provides builders for all major JDK functional interfaces.
Each builder adapts a `Throwing*` interface and adds exception handling DSL.

```java
// Reference-typed
Function<T,R>         function(ThrowingFunction<T,R>)
BiFunction<T,U,R>     biFunction(ThrowingBiFunction<T,U,R>)
Supplier<R>           supplier(ThrowingSupplier<R>)
Predicate<T>          predicate(ThrowingPredicate<T>)
Consumer<T>           consumer(ThrowingConsumer<T>)
BiConsumer<T,U>       biConsumer(ThrowingBiConsumer<T,U>)
UnaryOperator<T>      unaryOperator(ThrowingUnaryOperator<T>)
BinaryOperator<T>     binaryOperator(ThrowingBinaryOperator<T>)
Runnable              runnable(ThrowingRunnable)
Comparator<T>         comparator(ThrowingComparator<T>)

// Reference → primitive outputs
ToIntFunction<T>      toIntFunction(ThrowingToIntFunction<T>)
ToLongFunction<T>     toLongFunction(ThrowingToLongFunction<T>)
ToDoubleFunction<T>   toDoubleFunction(ThrowingToDoubleFunction<T>)
ToIntBiFunction<T,U>  toIntBiFunction(ThrowingToIntBiFunction<T,U>)
ToLongBiFunction<T,U> toLongBiFunction(ThrowingToLongBiFunction<T,U>)
ToDoubleBiFunction<T,U> toDoubleBiFunction(ThrowingToDoubleBiFunction<T,U>)

// Primitive inputs: builders exist for Int*, Long*, Double* variants and ObjInt/ObjLong/ObjDouble consumers
```

All `Throwing*` interfaces live in `io.github.yurtools.throwless.Throwing`.

---

## Exception Handling DSL

All builders support fluent exception handling before `build()` or `sneaky()`:

### For Returning Builders (e.g., Function, Supplier)

```java
.onException(Class<X>, e -> fallbackValue)    // typed fallback
.onException(fn, Class1.class, Class2.class)  // multiple types
.onExceptionDo(e -> fallbackValue)            // generic fallback
.onExceptionUse(fallbackValue)                // constant fallback
.wrapException(e -> new MyCustomException(e)) // wrap before rethrow
.execute(e -> metrics.log(e))                 // global hook
```

### For Void Builders (e.g., Runnable, Consumer)

```java
.handle(Class<X>, e -> log(e))     // typed handler
.handle(e -> log(e), ...)          // multiple types
.onException(e -> log(e))          // generic handler
.swallow(IOException.class)        // swallow exceptions silently
.wrapException(e -> transform(e))  // wrap before rethrow
.execute(e -> metrics.log(e))      // global hook
```

---

## Alternative Behavior per Exception Type

Some builders (e.g., `FunctionBuilder`, `SupplierBuilder`, `RunnableBuilder`) support **alternative lambdas** for specific exceptions:

```java
var safe = function(this::riskyCall)
      .onExceptionRun(IOException.class, t -> "fallback from IO")
      .onExceptionUse("default") // fallback if all else fails
      .sneaky();
```

This allows different behavior depending on the exception thrown.

---

## Examples

### 1. Streams with flatMap

```java
var lines = function(Files::lines)
      .onExceptionUse(Stream.<String>of()) // empty stream on failure
      .sneaky();

Stream.of(path1, path2)
      .flatMap(lines)
      .forEach(System.out::println);
```

### 2. Runnable with logging + swallow

```java
var task = runnable(this::mightThrow)
      .handle(e -> metrics.count("job.error"))
      .swallow(RuntimeException.class)
      .sneaky();
```

### 3. Function with typed fallback

```java
var safeLen = function(String::length)
      .onExceptionUse(0)
      .sneaky();
```

### 4. Alternative behavior

```java
var safeFn = function(this::riskyCall)
      .onExceptionRun(FileNotFoundException.class, t -> "file missing")
      .onExceptionUse("default")
      .sneaky();
```

---

## Ordering & Specificity

When exceptions occur:

1. `execute()` hook runs first if registered.
2. Most specific typed handler or alternative lambda wins (shortest class hierarchy distance).
3. If no typed match, generic handler/fallback is used.
4. If none match:

    * Returning builders → rethrow (wrapped if configured)
    * Void builders → swallowed if configured, otherwise rethrow

---

## Design Guarantees

* **Zero dependencies** – plain JDK only
* **Deterministic** exception matching by class distance + registration order
* **Thread-safety** – built lambdas are thread-safe; builders are not
* **Performance** – no overhead on the happy path; linear scan only when exception occurs

---

## Throwing Interfaces

All throwing counterparts are defined in `io.github.yurtools.throwless.Throwing` and mirror the JDK interfaces:

```java
@FunctionalInterface interface ThrowingFunction<T,R> { R apply(T t) throws Exception; }
@FunctionalInterface interface ThrowingSupplier<R>   { R get() throws Exception; }
@FunctionalInterface interface ThrowingRunnable      { void run() throws Exception; }
...
```
