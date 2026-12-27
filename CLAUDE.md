# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Java port of Roberto Grena's C++ "Five New Algorithms for the Computation of Sun Position from 2010 to 2110". See `README.md` for usage examples and sample output. Its Performance section describes a removed design (`Entity` classes, factories, `SunPosition.forSite`), so don't take architecture from it.

## Commands

The build targets Java 25 and the wrapper pins Gradle 9.9.4. `mise.toml` provides Liberica JDK 25 and a Gradle 9.x, so prefer `./gradlew` for the exact Gradle version.

Standard builds resolve from public repositories without credentials. `codegenomeUsername` and `codegenomePassword` (via `-P`, `gradle.properties`, or `ORG_GRADLE_PROJECT_*` loaded from the git-ignored `.env` by `mise.toml`) are only needed for private Code Genome artifacts.

```bash
./gradlew build                                              # compile, jar and everything in check
./gradlew test                                               # all tests
./gradlew test --tests '*AlgorithmFiveTest'                  # one class
./gradlew test --tests '*AlgorithmFiveTest.zenithMatchesReference*'      # one method (keep the trailing * for parameterized tests)
./gradlew test jacocoTestReport                              # coverage, in build/reports/jacoco
./gradlew pmdMain pmdTest                                    # static analysis (PMD), reports in build/reports/pmd
./gradlew check                                              # tests + PMD + coverage verification
```

Without a local JDK 25, run any of these in Docker:

```bash
docker run --rm -u "$(id -u):$(id -g)" -e GRADLE_USER_HOME=/gradle-home \
  -v "$HOME/.gradle":/gradle-home -v "$PWD":/repo -w /repo \
  eclipse-temurin:25-jdk ./gradlew --no-daemon test
```

PMD is configured in `build.gradle` with rules in `config/pmd/ruleset.xml` (main and test sources); `./gradlew check` and `./gradlew build` fail on violations, or if line or branch coverage drops below 90%.

## Architecture

All four public types live in `com.github.guillesup.fnacsp`:

- **`Site`** (record) — validated observer coordinates and air conditions (rejects `NaN` and out-of-range values in its compact constructor with `IllegalArgumentException`).
- **`Algorithm`** (enum: `ONE`–`FIVE`) — `compute(ZonedDateTime, Site)` validates the instant, derives time scales `t` and `te` (days from 2060-01-01 UTC, in Universal and Terrestrial Time), calls the constant's `equatorial(t, te, longitude)`, then applies hour angle shift, zenith, azimuth, parallax and refraction corrections, returning a `SunPosition`.
- **`SunPosition`** (record) — immutable result for one instant and `Site`. Its package-private `formatTable` also renders `SunEphemeris.toString()`.
- **`SunEphemeris`** (final class) — immutable series of `SunPosition` values. `compute(...)` computes the first position before listing the other instants, then computes those in parallel; `today` and `forDay` delegate to it with `FIVE` at one-minute steps.

### Adding an algorithm

1. Add a constant to the `Algorithm` enum implementing `equatorial(t, te, longitude)`. It returns an `Equatorial` with right ascension in [0, 2PI] and a raw hour angle: the shared `toPosition` shifts it, so don't normalize it in the constant.
2. Add a parameterized subclass of `AlgorithmTest` with reference values (tolerance 2e-5).

### Test reference values

For `Algorithm.ONE` to `FIVE`, expected values come from the C++ original, `src/test/resources/Sun_position_algorithms.h`, run with `Dt = 96.4 + 0.567 * (year - 2061)` (UTC year), never from the Java port's output. For `ONE` and `TWO`, negative right ascension is then shifted by +2PI. A new algorithm has no counterpart there, so take its values from an independent reference.

The header has no `main`, so write a throwaway driver outside the repository and build it with `g++ -I src/test/resources`. Arguments are UT hours, day, month, year, `Dt`, longitude, latitude, pressure, temperature; results are members. This one reproduces the 13h row in `AlgorithmFiveTest`:

```cpp
#include <cstdio>
#include "Sun_position_algorithms.h"
int main() {
    sunpos s(13.0, 25, 1, 2020, 96.4 + 0.567 * (2020 - 2061), 0.21787, 0.73117, 1.0, 20.0);
    s.Algorithm5();
    printf("%.6g %.6g %.6g %.6g %.6g\n", s.Zenith, s.Azimuth, s.RightAscension, s.Declination, s.HourAngle);
}
```

## Gotchas

- **Hour angle is not normalized to [-PI, PI]**: Java's `%` keeps the sign (matching `fmod` in C++), so values down to -3PI occur. This is documented in Javadoc and pinned by the reference test values. `AlgorithmTest.hourAngleInRange` checks [-3PI, PI].
- Right ascension is in [0, 2PI] for every algorithm: all five reduce it with `toConventionalRange()`. In `ONE` and `TWO` the reduction must come after the `hourAngle` calculation, which uses the unreduced value as the C++ does; reducing earlier changes the hour angle by 2PI for some dates near 2060.
- Angles are in radians, and longitude must be in [0, 2PI], so western longitudes can't be passed as negatives.
- Azimuth is in [-PI, PI], measured from the south and positive towards the west, not clockwise from north.
- `toString()` formats numbers in the default locale, so tests that assert on its text pin it with `@DefaultLocale("en-US")`.
- The constants in `Site` and `Algorithm` are the source of truth for valid ranges (for example, `Site.MAX_TEMP_CELSIUS` is `55.0`).
- `SunEphemeris` intervals include the start and exclude the end. `forDay` / `today` run to the next day's start in the zone, so they can be 23 or 25 hours long.
