# Scala 3 Features Examples

A small sbt project that demonstrates a handful of Scala 3 features. Each feature is
contained in a standalone runnable file under `src/main/scala/features`.

## Prerequisites

- JDK 17+
- sbt 1.10+
- The `io.github.serhiip::constellations-core` library published locally (via
  `sbt +publishLocal` in the [constellations](https://github.com/serhiip/constellations)
  repository). The version used in `build.sbt` matches the one in `~/.ivy2/local`.

## Running the examples

Each demo has its own `@main` / `IOApp.Simple` entry point. Run them with
`sbt "runMain features.<name>"`.

| Scala 3 feature                                                | File                                  | Entry point                                   |
| -------------------------------------------------------------- | ------------------------------------- | --------------------------------------------- |
| Type inference with `Validated` and semigroup syntax                 | `ValidatedSemigroupDemo.scala`        | `features.runValidatedSemigroupDemo`     |
| Type lambdas and partially applied types                             | `TypeLambdasDemo.scala`               | `features.runTypeLambdasDemo`            |
| `given` / `using` and extension methods                              | `GivenUsingExtensionsDemo.scala`      | `features.runGivenUsingExtensionsDemo`   |
| Enums (simple, parameterized, ADT, generic tree)                     | `EnumsDemo.scala`                     | `features.runEnumsDemo`                  |
| Given-based type-class derivation with `derives` and `Mirror`        | `GivenDerivationDemo.scala`           | `features.runGivenDerivationDemo`        |
| Macro-based derivation via `Dispatcher.generate` from constellations | `MacroDerivationDispatcherDemo.scala` | `features.MacroDerivationDispatcherDemo` |

Examples:

```bash
sbt "runMain features.runValidatedSemigroupDemo"
sbt "runMain features.runTypeLambdasDemo"
sbt "runMain features.runGivenUsingExtensionsDemo"
sbt "runMain features.runEnumsDemo"
sbt "runMain features.runGivenDerivationDemo"
sbt "runMain features.MacroDerivationDispatcherDemo"
```

## What each example demonstrates

### 1. `Validated` + semigroup syntax

`cats.data.Validated` accumulates errors using a `Semigroup`. The compiler infers the
error type chain (`NonEmptyChain[String]`) purely from how `.combine`, `mapN`, and
`invalidNec` are used, letting you accumulate every validation failure instead of
short-circuiting like `Either`.

### 2. Type lambdas and partially applied types

`[A] =>> Either[String, A]` and `[V] =>> Map[String, V]` are type lambdas that
produce a one-argument type constructor that satisfies `F[_]` shape requirements,
so they can be plugged into `Functor[F]` without defining a wrapper trait.

### 3. `given` / `using` and extension methods

A small `JsonLike` type class is defined with `given` instances, consumed via
`using` in `summarize`, and exposed through an `asJson` extension method. A second
group of `extension` methods shows adding multiple methods to `String` in one block.

### 4. Enums

Four flavours of Scala 3 enums: a plain enumeration, a parameterized enum
(HTTP statuses), an algebraic data type (shapes with `area`), and a generic
recursive enum (`Tree[+A]`).

### 5. Derivation based on `given`

A custom `Show` type class is defined with a `derives` clause backed by a
`Mirror`-based `inline given derived` method. `Person`, `Address`, and the `Role`
enum all gain a `Show` instance via `derives Show`.

### 6. Macro-based derivation (constellations `Dispatcher`)

`io.github.serhiip.constellations.Dispatcher.generate[IO](...)` is a Scala 3 macro
that inspects trait methods at compile time, produces a JSON-like schema for each
method, wires up parameter decoding, and routes incoming `FunctionCall`s to the
right implementation. The example demonstrates this with two simple services
(`Calculator` and `WeatherService`).
