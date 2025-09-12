# Throwless

> **Write lambdas, lose the try-catches.**

Throwless lets you pass **checked-throwing** method references and lambdas anywhere a standard
`java.util.function` is expected — while declaring a clear exception policy with a tiny, fluent DSL.

It supports the whole JDK family:

- **Reference-typed:** `Function`, `BiFunction`, `Supplier`, `Predicate`, `Consumer`, `BiConsumer`,
  `UnaryOperator`, `BinaryOperator`, `Comparator`, `Runnable`
- **Reference → primitive outputs:** `ToIntFunction`, `ToLongFunction`, `ToDoubleFunction` (+ Bi variants)
- **Primitive inputs:** `Int/Long/Double` functions, predicates, suppliers, (unary/binary) operators
- **ObjXConsumers:** `ObjIntConsumer`, `ObjLongConsumer`, `ObjDoubleConsumer`

### Why you might want this

- **Cleaner call sites:** keep business code readable; summarize error policy in one place.
- **Type-safe handlers:** most-specific exception wins (e.g., `FileNotFoundException` before `IOException`).
- **Selective swallow:** for void flows, choose which failures to ignore.
- **No magic:** result is a plain JDK functional interface; no runtime deps, no proxies.

See [`USAGE.md`](./USAGE.md) for details.
