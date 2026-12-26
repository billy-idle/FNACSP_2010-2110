# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Java port of Roberto Grena's C++ "Five New Algorithms for the Computation of Sun Position from 2010 to 2110". See `README.md` for usage examples and sample output.

## Commands

The wrapper is pinned to Gradle 4.7, which fails on JDK 21; use JDK 8 (as CI does). A system Gradle 9 is not a substitute, because `build.gradle` uses the removed `compile`/`testCompile` configurations. `gradlew` is not marked executable, so run it through `sh`.

```bash
sh gradlew build                                              # compile, test, jar
sh gradlew test                                               # all tests
sh gradlew test --tests '*AlgorithmFiveTest'                  # one class
sh gradlew test --tests '*AlgorithmFiveTest.zenithAtUT*'      # one method (keep the trailing * for parameterized tests)
sh gradlew test jacocoTestReport                              # coverage, in build/reports/jacoco
```

Without a local JDK 8, run any of these in Docker:

```bash
docker run --rm -u "$(id -u):$(id -g)" -e GRADLE_USER_HOME=/gradle-home \
  -v "$HOME/.gradle":/gradle-home -v "$PWD":/repo -w /repo \
  eclipse-temurin:8-jdk sh gradlew --no-daemon test
```

No linter is configured. There is no `.gitignore`, so `build/` and `.gradle/` show up as untracked; don't commit them.

## Architecture

`SunEphemeris` (series over a time range, computed in parallel) → `SunPosition` (facade, one instant) → `AlgorithmFactory` → `EntityFactory` (validated inputs) → `Algorithm`.

- **`Algorithm` is a template method.** The final `compute()` derives the time scales `t` and `te`, calls the subclass's `setAccuracyLevel()`, then does the shared work: hour angle shift, zenith, azimuth and refraction. Subclasses only implement `setAccuracyLevel()`, which reads `t`, `te` and `longitude` and must set `rightAscension`, `declination` and `hourAngle`. Results are only meaningful after `compute()`.
- **Both factories use reflection on simple class names**, resolved within the package of `Algorithm` or `Entity`. Renaming or moving those classes breaks lookups at runtime, not at compile time.
- **Entities validate themselves** in the `Entity` constructor through `assesInput()`. `EntityFactory` looks for a public `double` constructor, then a `ZonedDateTime` one.
- **Errors:** out-of-range input through the facade surfaces as `EntityFactoryException`. The exception classes are package-private and put the cause in the message text rather than chaining it.

### Adding an algorithm

1. Add a public class extending `Algorithm` in `fnacsp.template.algorithms`, with a public constructor taking five `Entity` arguments in the order time, longitude, latitude, pressure, temperature. They share one type, so the compiler won't catch a swap.
2. Add its name to `AlgorithmFactory.getClassNames()` and update `AlgorithmFactoryTest`.
3. Add a parameterized subclass of `AlgorithmTest` with reference values (tolerance 1e-4).

## Gotchas

- **Hour angle is not actually normalized to [-PI, PI]**, despite the Javadoc: Java's `%` keeps the sign, so values such as -9.26 occur. The expected test values pin this behaviour, so correcting the range means updating them too. The hour angle and right ascension range tests are `@Ignore`d for this reason, which accounts for the skipped tests.
- Right ascension: `AlgorithmOne` and `AlgorithmTwo` use a plain `%` (can be negative); Three, Four and Five use `atan2` and add 2PI when negative.
- `AlgorithmTest.decimalTimeToZonedDateTime()` shadows `hour` with a truncated int, so fractional hours in test rows are silently dropped.
- Angles are in radians, and longitude must be in [0, 2PI], so western longitudes can't be passed as negatives.
- The constants in the entity classes are the source of truth for valid ranges. For example, the maximum temperature is 55.0 there but 54.0 in the README and some Javadoc.
- `SunEphemeris` is package-private, so the README example only compiles inside `com.github.guillesup.se`.
