# Throwless — Usage Recipes

A grab‑bag of realistic snippets that you can paste into tests or production code. All examples assume the following import:

```java
import static java.util.stream.Collectors.toList;
```

## Streams

### 1) Map with fallback on parse errors

```java
List<Integer> ints = Stream.of("1", "x", "3", "")
    .map(s ->
        Throwless.value(() -> Integer.parseInt(s))
                 .recover(() -> -1, NumberFormatException.class)
                 .catchException(Throwable::printStackTrace)
                 .buildd()
    )
    .collect(toList());
// [1, -1, 3, -1]
```

### 2) Remove only if predicate succeeds; on error keep the element

```java
List<String> xs = new ArrayList<>(List.of("ok", "err", "fine"));

Predicate<String> p = s ->
    Throwless.value(() -> {
                if ("err".equals(s)) throw new IOException();
                return s.length() <= 2;
            })
            .recover(() -> false, IOException.class)   // error ⇒ keep
            .catchException(Throwable::printStackTrace)
            .buildd();

xs.removeIf(p);
// => ["err", "fine"]
```

### 3) Comparator with throwing key extractor

```java
List<String> xs = new ArrayList<>(List.of("aa","b","ccc","boom"));
Function<String, Integer> key = s ->
    Throwless.value(() -> {
                if ("boom".equals(s)) throw new IOException();
                return s.length();
            })
            .recover(() -> Integer.MAX_VALUE, IOException.class)
            .catchException(Throwable::printStackTrace)
            .buildd();

xs.sort(Comparator.comparing(key));
// => [b, aa, ccc, boom]
```

### 4) Primitive IntStream with arithmetic fallback

```java
int[] out = IntStream.of(10, 0, 5)
    .map(x ->
        Throwless.value(() -> 100 / x)
                 .recover(() -> -1, ArithmeticException.class)
                 .catchException(Throwable::printStackTrace)
                 .buildd()
    )
    .toArray();
// => [10, -1, 20]
```

## Optionals

```java
String got = Optional.<String>empty().orElseGet(
    () -> Throwless.value(() -> { throw new IOException(); })
                   .recover(() -> "ok", IOException.class)
                   .catchException(Throwable::printStackTrace)
                   .buildd()
);
// => "ok"
```

## Executors & Concurrency

### 1) Runnable in a Thread (recover and continue)

```java
AtomicInteger steps = new AtomicInteger();
Runnable r = () -> {
    Throwless.run(() -> {
                steps.incrementAndGet();
                throw new IOException("boom");
            })
            .recover(IOException.class)                // swallow
            .catchException(Throwable::printStackTrace)
            .buildd();
    steps.incrementAndGet(); // continues
};
new Thread(r, "throwless").start();
```

### 2) Callable with fallback result

```java
Callable<String> c = () ->
    Throwless.value(() -> { throw new IOException(); })
             .recover(() -> "fallback", IOException.class)
             .catchException(Throwable::printStackTrace)
             .buildd();

String result = Executors.newSingleThreadExecutor().submit(c).get();
// => "fallback"
```

### 3) ScheduledExecutorService (fixed‑rate Runnable)

```java
ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();
Runnable task = () ->
    Throwless.run(this::tick)               // some void method that may throw
             .recover(IOException.class)    // keep the schedule alive
             .catchException(Throwable::printStackTrace)
             .buildd();
ses.scheduleAtFixedRate(task, 0, 1, TimeUnit.SECONDS);
```

### 4) CompletableFuture

```java
CompletableFuture<Integer> cf =
    CompletableFuture.supplyAsync(() ->
        Throwless.value(() -> mightThrowAndReturn())
                 .recover(() -> -1, SomeCheckedException.class)
                 .catchException(Throwable::printStackTrace)
                 .buildd()
    );
```

## Consumers (void bodies)

Use `run(...)` inside the body you pass to `forEach`, etc.

```java
List<String> src = List.of("a", null, "b");
StringBuilder sb = new StringBuilder();

src.forEach(x ->
    Throwless.run(() -> {
                if (x == null) throw new IOException();
                sb.append(x);
            })
            .recover(IOException.class)                // swallow
            .catchException(Throwable::printStackTrace)
            .buildd()
);
```

## Contract checks (tests)

**Recovered error** (handled by `recover/ignore`):  
- `beforeCatch` does **not** run (by design).  
- `catchException` **does** run.

**Unhandled error** (no matching recovery):  
- `beforeCatch` **does** run.  
- `catchException` **does** run.  
- Error is rethrown (wrapped if needed).

Consider adding `onFinally(...)` (always) or `onUnhandled(...)` (propagating only) as future extensions if you need finer control.

## Tips

- Put **more specific** exception classes first if you chain multiple `recover(...)` calls.
- Keep builders inside lambdas; they’re not thread‑safe.
- Prefer logging (`catchException`) over `printStackTrace` in production.
