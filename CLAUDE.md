# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Java port of Roberto Grena's C++ "Five New Algorithms for the Computation of Sun Position from 2010 to 2110". See `README.md` for usage examples and sample output.

## Commands

The build targets Java 21 and the wrapper pins Gradle 8.14.9. `mise.toml` provides Liberica JDK 21 and a Gradle 8.x, so prefer `./gradlew` for the exact Gradle version.

Standard builds and OpenRewrite resolve from public repositories without credentials. `codegenomeUsername` and `codegenomePassword` (via `-P`, `gradle.properties`, or `ORG_GRADLE_PROJECT_*` loaded from the git-ignored `.env` by `mise.toml`) are only needed for private Code Genome artifacts.

```bash
./gradlew build                                              # compile, jar and everything in check
./gradlew test                                               # all tests
./gradlew test --tests '*AlgorithmFiveTest'                  # one class
./gradlew test --tests '*AlgorithmFiveTest.zenithMatchesReference*'      # one method (keep the trailing * for parameterized tests)
./gradlew test jacocoTestReport                              # coverage, in build/reports/jacoco
./gradlew pmdMain pmdTest                                    # static analysis (PMD), reports in build/reports/pmd
./gradlew check                                              # tests + PMD + coverage verification
./gradlew rewriteDryRun                                      # OpenRewrite (UpgradeToJava21): write a patch only
./gradlew rewriteRun                                         # same recipe, modifies sources in place
```

Without a local JDK 21, run any of these in Docker:

```bash
docker run --rm -u "$(id -u):$(id -g)" -e GRADLE_USER_HOME=/gradle-home \
  -v "$HOME/.gradle":/gradle-home -v "$PWD":/repo -w /repo \
  eclipse-temurin:21-jdk ./gradlew --no-daemon test
```

PMD is configured in `build.gradle` with rules in `config/pmd/ruleset.xml` (main and test sources); `./gradlew check` and `./gradlew build` fail on violations, or if line or branch coverage drops below 90%. Reports are written to `build/reports/pmd/`.

## Architecture

`SunEphemeris` (series over a time range, computed in parallel) → `SunPosition` (facade, one instant) → `AlgorithmFactory` → `EntityFactory` (validated inputs) → `Algorithm`.

- **`Algorithm` is a template method.** The final `compute()` derives the time scales `t` and `te`, calls the subclass's `setAccuracyLevel()`, then does the shared work: hour angle shift, zenith, azimuth and refraction. Subclasses only implement `setAccuracyLevel()`, which reads `t`, `te` and `longitude` and must set `rightAscension`, `declination` and `hourAngle`. Results are only meaningful after `compute()`.
- **Both factories use reflection on simple class names**, resolved within the package of `Algorithm` or `Entity`. Renaming or moving those classes breaks lookups at runtime, not at compile time.
- **Entities validate themselves** in the `Entity` constructor through `assesInput()`. `EntityFactory` looks for a public `double` constructor, then a `ZonedDateTime` one.
- **Errors:** out-of-range input through the facade surfaces as `EntityFactoryException`. The exception classes are package-private; `AlgorithmFactoryException` and `EntityFactoryException` include the cause in the message text and chain it.

### Adding an algorithm

1. Add a public class extending `Algorithm` in `fnacsp.template.algorithms`, with a public constructor taking five `Entity` arguments in the order time, longitude, latitude, pressure, temperature. They share one type, so the compiler won't catch a swap.
2. Add its name to `AlgorithmFactory.getClassNames()` and update `AlgorithmFactoryTest`.
3. Add a parameterized subclass of `AlgorithmTest` with reference values (tolerance 2e-5).

### Test reference values

For AlgorithmOne to Five, expected values come from the C++ original, `src/test/resources/Sun_position_algorithms.h`, run with `Dt = 96.4 + 0.567 * (year - 2061)`, never from the Java port's output. For One and Two, negative right ascension is then shifted by +2PI. A new algorithm has no counterpart there, so take its values from an independent reference.

## Gotchas

- **Hour angle is not actually normalized to [-PI, PI]**, despite the Javadoc: Java's `%` keeps the sign, so values such as -9.26 occur. The expected test values pin this behaviour, so correcting the range means updating them too. `AlgorithmTest.hourAngleInRange` therefore checks the range actually produced, [-3PI, PI].
- Right ascension is in [0, 2PI] for every algorithm: One and Two call `shiftRightAscensionToItsConventionalRange()`, while Three, Four and Five use `atan2` and add 2PI when negative themselves. In One and Two the shift must stay after the `hourAngle` calculation, which uses the unshifted value as the C++ does; moving it earlier changes the hour angle by 2PI for some dates near 2060.
- Angles are in radians, and longitude must be in [0, 2PI], so western longitudes can't be passed as negatives.
- The constants in the entity classes are the source of truth for valid ranges. For example, the maximum temperature is 55.0 there but 54.0 in the README and some Javadoc.
- `SunEphemeris` intervals include the start and exclude the end. The default day runs to the next day's start in the zone, so it can be 23 or 25 hours long.
- `SunEphemeris` is package-private, so the README example only compiles inside `com.github.guillesup.se`.
