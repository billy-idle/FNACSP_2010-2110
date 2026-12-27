# Five New Algorithms for the Computation of Sun Position from 2010 to 2110 in Java Language

Proposed by [Dr. Roberto Grena.](https://www.researchgate.net/profile/Roberto_Grena)  
Implemented in Java language by [Guillermo Guzmán Sánchez.](mailto:guillesupremacy@duck.com) 

## Table of Contents

- [Overview](#overview)
- [Requirements and build](#requirements-and-build)
- [Static analysis with PMD](#static-analysis-with-pmd)
- [Sun Position Class Diagram](#sun-position-class-diagram)
- [How to compute the sun position](#how-to-compute-the-sun-position)
- [Printing the sun position](#printing-the-sun-position)
- [Angles, units and ranges](#angles-units-and-ranges)
- [Sun Ephemeris](#sun-ephemeris)
- [Sun Ephemeris Class Diagram](#sun-ephemeris-class-diagram)
- [How to compute the sun ephemeris](#how-to-compute-the-sun-ephemeris)
- [Printing the sun ephemeris](#printing-the-sun-ephemeris)
- [Performance](#performance)
  - [Running the benchmark](#running-the-benchmark)
  - [Methodology](#methodology)
- [Reference](#reference)
- [License](#license)

## Overview

This project is based on the [original C++ source code](http://www.solaritaly.enea.it/StrSunPosition/SunPositionEn.php) (if that site is unreachable, a [copy is kept in this repository](src/test/resources/Sun_position_algorithms.h)), translated into modern Java (Java 25) as four public types in `com.github.guillesup.fnacsp`: `Site`, `Algorithm` (`ONE`–`FIVE`), `SunPosition`, and `SunEphemeris`.

The algorithms run from `ONE`, the simplest, to `FIVE`, the most precise. The paper reports maximum errors from about 0.19° (`ONE`) to 0.0027° (`FIVE`).

[How `Algorithm.java` works](ALGORITHM.md) explains the computation step by step, with diagrams.

## Requirements and build

Java 25 is required. The Gradle wrapper is included:

```bash
./gradlew build   # compiles, tests, runs the checks and writes build/libs/5NACSP-1.0.jar
```

Add that jar to your classpath to use the library. It has no runtime dependencies.

## Static analysis with PMD

[PMD](https://pmd.github.io/) 7.30.0 checks both the main and the test sources through Gradle's `pmd` plugin, so there is nothing else to install. It runs as part of `./gradlew check` and `./gradlew build`, and any violation fails the build.

```bash
./gradlew pmdMain pmdTest          # both source sets
./gradlew pmdMain                  # main sources only
./gradlew pmdTest                  # test sources only
./gradlew build -x pmdMain -x pmdTest   # build without PMD, for a local try-out
```

Violations are printed to the console. The full reports are in `build/reports/pmd/`, as `main.html` and `test.html`, with XML versions beside them. PMD may also warn about `auxClasspath` and `jrt-fs.jar`; that warning is not a violation and does not fail the build.

### Rulesets

| File | Applies to | Contents |
|---|---|---|
| [`config/pmd/ruleset.xml`](config/pmd/ruleset.xml) | main sources | The Java `bestpractices`, `errorprone`, `design`, `performance`, `security` and `multithreading` categories, plus a few `codestyle` rules |
| [`config/pmd/test-ruleset.xml`](config/pmd/test-ruleset.xml) | test sources | Everything in `ruleset.xml`, minus `UnitTestContainsTooManyAsserts`, `UnitTestAssertionsShouldIncludeMessage` and `TooManyMethods` |

The main ruleset also turns off `DataClass`, `LoosePackageCoupling` and `LawOfDemeter`, and lets conditions compare against `-1`, `0` and `0.0` without a named constant. The XML comments give the reasons for the exclusions.

### Changing the rules

- To turn off or configure a rule for the whole project, edit `ruleset.xml` and add a comment saying why. For tests only, edit `test-ruleset.xml`.
- To silence a single case, annotate the narrowest element with `@SuppressWarnings("PMD.RuleName")`, or end the offending line with `// NOPMD - reason`.
- To upgrade PMD, change `toolVersion` in the `pmd` block of [`build.gradle`](build.gradle).

## Sun Position Class Diagram

```mermaid
classDiagram
    direction TB
    class Site {
        <<record>>
        longitude
        latitude
        pressure
        temperature
    }
    class Algorithm {
        <<enumeration>>
        ONE
        TWO
        THREE
        FOUR
        FIVE
        +compute(ZonedDateTime, Site) SunPosition
    }
    class SunPosition {
        <<record>>
        zonedDateTime
        site
        rightAscension
        declination
        hourAngle
        zenith
        azimuth
        +now(ZoneId, Site)$ SunPosition
        +isDaytime() boolean
        +timeOfDay() String
        +toString() String
    }

    Algorithm ..> Site : reads
    Algorithm ..> SunPosition : creates
    SunPosition *-- "1" Site
```

## How to compute the sun position

`compute` returns a finished, immutable result. An input that is out of range or `NaN` throws an `IllegalArgumentException`.

There are two ways to compute the sun position:

1. Use the highest precision algorithm (`Algorithm.FIVE`) at the current instant from the system clock:

```java
import com.github.guillesup.fnacsp.Algorithm;
import com.github.guillesup.fnacsp.Site;
import com.github.guillesup.fnacsp.SunPosition;
import java.time.ZoneId;
import java.time.ZonedDateTime;
```

```java
Site site = new Site(
        0.21787,   // longitude, [0, 2PI] rad east of Greenwich
        0.73117,   // latitude,  [-PI/2, PI/2] rad
        1.0,       // pressure,  [0.85862324204293, 1.0696274364668] atm
        20.0);     // temperature, [-89.2, 55.0] °C

SunPosition sp = SunPosition.now(ZoneId.of("Europe/Rome"), site);
```

2. Choose any algorithm (`Algorithm.ONE` through `Algorithm.FIVE`) and pass a specific `ZonedDateTime`:

```java
ZonedDateTime romeZDT = ZonedDateTime.of(2020, 1, 25, 13, 30, 0, 0, ZoneId.of("Europe/Rome"));
Site site = new Site(0.21787, 0.73117, 1.0, 20.0);

SunPosition sp = Algorithm.FIVE.compute(romeZDT, site);
```

*For more information about time zones, see: <https://en.wikipedia.org/wiki/List_of_tz_database_time_zones>*

## Printing the sun position

```java
System.out.println(sp);
```

```console
Sun Ephemeris for Europe/Rome at Long. 0.217870 and Lat. 0.731170 on January 25 of 2020

Time       Zenith     Azimuth    Right Asc.    Declination     Hour Angle    Pres.    Temp.      ToD
13:30:00    1.097       0.315       5.364         -0.332         -5.988       1.0      20.0   Daytime

* angles in radians (rad)
* Pressure in atmospheres (atm)
* Temperature in Celsius degrees (°C)
* ToD stands for "Time of Day"
```

## Angles, units and ranges

| Value | Meaning |
|---|---|
| Instant | 2010-01-01T00:00 to 2110-01-01T00:00 UTC, both included, given in any time zone |
| Longitude | [0, 2PI] rad east of Greenwich. Pass a western longitude as 2PI minus its size |
| Latitude | [-PI/2, PI/2] rad, positive to the north |
| Right ascension | [0, 2PI] rad |
| Declination | [-PI/2, PI/2] rad |
| Hour angle | Radians, **not** normalized to [-PI, PI]; it can be as low as -3PI |
| Zenith | [0, PI] rad, corrected for parallax and atmospheric refraction |
| Azimuth | [-PI, PI] rad, measured from the **south**, positive towards the west (not clockwise from north) |

To get a compass bearing in degrees (clockwise from north):

```java
double bearing = (Math.toDegrees(sp.azimuth()) + 180) % 360;
```

## Sun Ephemeris

`SunEphemeris` computes a series of `SunPosition` values in parallel. `SunEphemeris.today(zoneId, site)` gives today's ephemeris minute by minute using `Algorithm.FIVE`; `SunEphemeris.forDay(date, zoneId, site)` does the same for a specific date; and `SunEphemeris.compute(algorithm, step, start, end, site)` handles arbitrary intervals and steps.

## Sun Ephemeris Class Diagram

```mermaid
classDiagram
    direction TB
    class SunEphemeris {
        +today(ZoneId, Site)$ SunEphemeris
        +forDay(LocalDate, ZoneId, Site)$ SunEphemeris
        +compute(Algorithm, ChronoUnit, ZonedDateTime, ZonedDateTime, Site)$ SunEphemeris
        +site() Site
        +positions() List~SunPosition~
        +toString() String
    }
    class SunPosition {
        <<record>>
        +isDaytime() boolean
        +timeOfDay() String
        +toString() String
    }

    SunEphemeris *-- "1..*" SunPosition : creates
```

## How to compute the sun ephemeris

```java
import com.github.guillesup.fnacsp.Algorithm;
import com.github.guillesup.fnacsp.Site;
import com.github.guillesup.fnacsp.SunEphemeris;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
```

```java
Site site = new Site(0.21787, 0.73117, 1.0, 20.0);
ZoneId rome = ZoneId.of("Europe/Rome");

// today, minute by minute, with Algorithm.FIVE
SunEphemeris se = SunEphemeris.today(rome, site);

// a given date, minute by minute, with Algorithm.FIVE
SunEphemeris day = SunEphemeris.forDay(LocalDate.of(2018, 11, 19), rome, site);

// any algorithm, step and interval: here, hourly from 06:00 up to 18:00
SunEphemeris hours = SunEphemeris.compute(Algorithm.THREE, ChronoUnit.HOURS,
        ZonedDateTime.of(2020, 1, 25, 6, 0, 0, 0, rome),
        ZonedDateTime.of(2020, 1, 25, 18, 0, 0, 0, rome),
        site);
```

An interval includes its start and excludes its end, so `hours` runs from 06:00 to 17:00. A day can be 23 or 25 hours long where the clocks change.

## Printing the sun ephemeris

```java
System.out.println(se);
```

```console
Sun Ephemeris for Europe/Rome at Long. 0.217870 and Lat. 0.731170 on November 19 of 2018

Time       Zenith     Azimuth    Right Asc.    Declination     Hour Angle    Pres.    Temp.      ToD
00:00:00    2.748      -3.091       4.088         -0.338         -9.404       1.0      20.0     Night
00:01:00    2.748      -3.081       4.088         -0.338         -9.400       1.0      20.0     Night
00:02:00    2.748      -3.070       4.088         -0.338         -9.396       1.0      20.0     Night
...
07:10:00    1.561      -1.105       4.094         -0.339         -7.528       1.0      20.0   Daytime
07:11:00    1.558      -1.102       4.094         -0.339         -7.524       1.0      20.0   Daytime
07:12:00    1.556      -1.099       4.094         -0.339         -7.520       1.0      20.0   Daytime
...
23:59:00    2.753      -3.104       4.107         -0.342         -9.410       1.0      20.0     Night

* angles in radians (rad)
* Pressure in atmospheres (atm)
* Temperature in Celsius degrees (°C)
* ToD stands for "Time of Day"
```

## Performance

Measured on 26 December 2026 with `Algorithm.FIVE` at commit `97ce5d2`. The figures depend on the machine, so compare them with each other rather than treating them as guarantees.

Median time to create a whole series, on 12 logical processors. *Parallel* is `SunEphemeris.compute()`; *sequential* is the same work on a single thread.

| Positions | First run, sequential | First run, parallel | Warmed up, sequential | Warmed up, parallel |
|---|---|---|---|---|
| 24 | 10 ms | 12 ms | 0.007 ms | 0.011 ms |
| 1,440 | 18 ms | 16 ms | 0.48 ms | 0.14 ms |
| 44,640 | 50 ms | 42 ms | 12 ms | 2.9 ms |
| 525,600 | 225 ms | 118 ms | 147 ms | 35 ms |

The same measurement with the JVM limited to 2 processors:

| Positions | First run, sequential | First run, parallel | Warmed up, sequential | Warmed up, parallel |
|---|---|---|---|---|
| 24 | 10 ms | 12 ms | 0.007 ms | 0.005 ms |
| 1,440 | 18 ms | 18 ms | 0.49 ms | 0.30 ms |
| 44,640 | 58 ms | 50 ms | 12 ms | 7.1 ms |
| 525,600 | 253 ms | 189 ms | 147 ms | 83 ms |

Once warmed up, a day in minutes (1,440 positions) takes well under a millisecond, and the parallel stream computes it about 3.5 times faster on 12 processors. It costs up to about 2 ms on the first run of a very short series.

### Running the benchmark

The harness is in [`benchmark/`](benchmark): [`Bench.java`](benchmark/Bench.java) times one series in one JVM, and [`run.py`](benchmark/run.py) starts the JVMs and prints both tables. It needs Python 3 and a JDK 25 with `java` and `javac` on the `PATH`.

```bash
./gradlew clean jar
python3 benchmark/run.py            # full run, about 15 minutes on the machine below
python3 benchmark/run.py --jvms 1   # quick check that it works; too noisy to publish
```

Close other heavy programs first. After a new run, update the tables, the date, the commit and the environment in this section.

### Methodology

**Environment:** AMD Ryzen 5 7535HS (6 cores, 12 threads), `performance` CPU governor, Linux, Liberica JDK 25.0.5.1, default JVM options except `-XX:ActiveProcessorCount` (12 or 2). The machine was nearly idle but not isolated from other processes.

**Harness:** a small standalone program timed with `System.nanoTime()`, run against the built jar. It is not a JMH benchmark.

- Each series starts at 2027-01-01T00:00 UTC. The 24 positions are one hour apart, the others one minute apart.
- Each timing covers creating and computing every position. Formatting is not included.
- *Sequential* repeats the code of `SunEphemeris.compute()` with `stream()` in place of `parallelStream()`.
- *First run* is the first series in a fresh JVM, so it includes class loading and, for parallel, starting the thread pool.
- *Warmed up* is the median of the second half of repeated runs in one JVM: at least 300 runs, or 3,000,000 divided by the number of positions if larger.
- Each figure is the median over 15 separate JVMs (5 for 525,600 positions).
- `-XX:ActiveProcessorCount=2` changes how many processors the JVM assumes but does not pin it to two cores.

## Reference

R. Grena, "Five new algorithms for the computation of sun position from 2010 to 2110", *Solar Energy*, 86(5), 1323–1337, 2012. [doi:10.1016/j.solener.2012.01.024](https://doi.org/10.1016/j.solener.2012.01.024)

The history of the move from Java 8 to Java 25 is in [MIGRATION.md](MIGRATION.md).

## License

[MIT](License.md)
