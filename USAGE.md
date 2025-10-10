# Throwless — Usage

Short, practical recipes aligned with the actual API.

## Streams

### Map with fallback
```java
List<Integer> ints = Stream.of("1","x","3","")
    .map(s -> Throwless.supply(() -> Integer.parseInt(s))
                        .recover(() -> -1, NumberFormatException.class)
                        .catchException(Throwable::printStackTrace)
                        .build())
    .toList();
```

### Keep on predicate error
```java
var xs = new ArrayList<>(List.of("ok","err","fine"));
Predicate<String> p = s -> Throwless.supply(() -> {
                                if ("err".equals(s)) throw new IOException();
                                return s.length() <= 2;
                            })
                            .recover(() -> false, IOException.class)
                            .catchException(Throwable::printStackTrace)
                            .build();
xs.removeIf(p); // ["err","fine"]
```

### Comparator with throwing key extractor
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

## Executors

### Runnable (void) — swallow specific error and always finalize
```java
Runnable r = () -> Throwless.run(() -> {
                        // work
                        throw new IOException();
                    })
                    .ignore(IOException.class)        // or .recover(IOException.class)
                    .catchException(Throwable::printStackTrace)
                    .doFinally(() -> metrics.inc("done"))
                    .build();
new Thread(r).start();
```

### Callable — fallback value
```java
Callable<String> c = () -> Throwless.supply(() -> dangerous())
                                   .recover(() -> "fallback", IOException.class)
                                   .build();
```

## Optionals

```java
String v = Optional.<String>empty().orElseGet(
    () -> Throwless.supply(() -> open())
                   .recover(() -> "N/A", IOException.class)
                   .build()
);
```

## Propagation with wrapping

```java
Throwless.supply(() -> risky())
         .catchException(log::error)              // observe
         .mapException(t -> new IllegalStateException("context", t)) // only if unhandled
         .build(); // may throw wrapped exception
```
Sneaky rethrow of unhandled exceptions. Any exception that isn’t handled by recover(...)/ignore(...) is rethrown using a sneaky throw (no throws clause required). This preserves the original stack trace and lets you mapException(...) to a checked type if you want stronger typing for callers. Because the rethrow is sneaky, callers outside the lambda can still catch that checked exception normally—even though the functional signature doesn’t declare it. Note that mapException(...) runs only for unhandled exceptions and does not affect which recover(...) rules match.

## Preparing JDK functional interfaces

```java
Supplier<String> sup = Throwless.supply(this::fetch).recover(() -> "x", IOException.class).prepare();
Runnable run = Throwless.run(this::tick).ignore(IOException.class).prepare();
```

Tips:
- Place more specific exception classes first if you add multiple `recover(...)` calls.
- Prefer typed `catchException(handler, IOException.class)` when you care about certain kinds of failures.
