# Five New Algorithms for the Computation of Sun Position from 2010 to 2110 in Java Language

Proposed by [Dr. Roberto Grena.](https://www.researchgate.net/profile/Roberto_Grena)  
Implemented in Java language by [Guillermo Guzmán Sánchez.](mailto:guillesupremacy@duck.com) 

## Table of Contents

- [Overview](#overview)
- [Sun Position Class Diagram](#sun-position-class-diagram)
- [How to compute the sun position](#how-to-compute-the-sun-position)
- [Printing the sun position](#printing-the-sun-position)
- [Sun Ephemeris](#sun-ephemeris)
- [Sun Ephemeris Class Diagram](#sun-ephemeris-class-diagram)
- [How to compute the sun ephemeris](#how-to-compute-the-sun-ephemeris)
- [Printing the sun ephemeris](#printing-the-sun-ephemeris)
- [Performance](#performance)
  - [Creating positions](#creating-positions)
  - [Sequential and parallel computation](#sequential-and-parallel-computation)
  - [Methodology](#methodology)
- [From Java 8 to Java 25](#from-java-8-to-java-25)
  - [OpenRewrite setup used for the migration](#openrewrite-setup-used-for-the-migration)

## Overview

This project is based on the [original C++ source code](http://www.solaritaly.enea.it/StrSunPosition/SunPositionEn.php), translated into modern Java (Java 25) as four public types in `com.github.guillesup.fnacsp`: `Site`, `Algorithm` (`ONE`–`FIVE`), `SunPosition`, and `SunEphemeris`.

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

A position is computed immediately. An input out of range throws an `IllegalArgumentException`.

There are two ways to compute the sun position:

1. Use the highest precision algorithm (`Algorithm.FIVE`) at the current instant from the system clock:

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
Site site = new Site(0.21787, 0.73117, 1.0, 20.0);

SunEphemeris se = SunEphemeris.today(ZoneId.of("Europe/Rome"), site);
```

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

Measured on 26 December 2026 with `AlgorithmFive`, at commit `85afa33`, **before the design was simplified**. The constructor caches, `Entity` classes and separate `compute()` step described below no longer exist, and these figures have not been measured again. The figures depend on the machine, so compare them with each other rather than treating them as guarantees.

### Creating positions

Most of the time needed for a series used to go into creating the objects, not into the astronomy. Each `SunPosition` repeated its reflective lookups, and creating each `Time` entity threw and caught a `NoSuchMethodException`. Both factories now cache constructors, and `SunEphemeris` uses `SunPosition.forSite(...)`, which validates the site values once and shares their entities across the series.

Time to create 1,440 positions (one day in minutes):

| Path | Time |
|---|---|
| Before the change (`new SunPosition(...)`) | about 4–6 ms |
| Constructor caching (`new SunPosition(...)`) | about 0.16–0.51 ms, mostly 0.45 ms |
| Constructor caching and shared site entities (`SunPosition.forSite(...)`) | about 0.09–0.24 ms |

Before the change, creating 1,440 `Time` entities took 1.7–3.1 ms through `EntityFactory` and about 0.04 ms with `new Time(...)`. `compute()` was not changed and mostly took about 0.35–0.5 ms for the same positions; one sample reached 1.4 ms.

### Sequential and parallel computation

`SunEphemeris.compute()` uses a parallel stream. Median time to compute a series on 12 logical processors:

| Positions | First run, sequential | First run, parallel | Warmed up, sequential | Warmed up, parallel |
|---|---|---|---|---|
| 24 | 1.2 ms | 2.5 ms | 0.005 ms | 0.007 ms |
| 1,440 | 7.5 ms | 4.5 ms | 0.37 ms | 0.08 ms |
| 44,640 | 26 ms | 18 ms | 11 ms | 1.8 ms |
| 525,600 | 154 ms | 41 ms | 132 ms | 21 ms |

The same measurement with the JVM limited to 2 processors:

| Positions | First run, sequential | First run, parallel | Warmed up, sequential | Warmed up, parallel |
|---|---|---|---|---|
| 24 | 1.2 ms | 2.3 ms | 0.005 ms | 0.004 ms |
| 1,440 | 7.6 ms | 6.4 ms | 0.37 ms | 0.20 ms |
| 44,640 | 36 ms | 28 ms | 11 ms | 5.9 ms |
| 525,600 | 157 ms | 91 ms | 132 ms | 68 ms |

The parallel stream was kept. It is faster for the default one-day series, and the roughly 1 ms it costs on the first run of a very short series does not justify a size threshold.

### Methodology

**Environment:** AMD Ryzen 5 7535HS (6 cores, 12 threads), `performance` CPU governor, Linux, Liberica JDK 25.0.5.1, default JVM options except `-XX:ActiveProcessorCount` (12 or 2) in the sequential and parallel runs. The machine was not isolated from other processes.

**Harness:** small standalone programs timed with `System.nanoTime()`, compiled with `javac` against the main sources. They are not JMH benchmarks and are not part of this repository.

**Creating positions:**

- One JVM, single-threaded, 300 rounds. Each round created 1,440 positions one minute apart, computed them and read their zenith angles so the work could not be discarded.
- The ranges cover the single rounds sampled every 50 rounds (six per run). They are not averages.
- "Before" is commit `fa1d088`. The same inputs gave the same sum of zenith angles before and after the change.
- The `Time` entity comparison used a separate run of 300 rounds of 1,440 creations, sampled every 100 rounds.

**Sequential and parallel computation:**

- Only the `compute()` calls on a list of `SunPosition` objects were timed, using `stream()` or `parallelStream()`. `SunEphemeris` itself was not timed, and object creation is excluded.
- *First run* is the first `compute()` pass in a fresh JVM, after the objects had been created.
- *Warmed up* is the median of the second half of repeated passes in one JVM: at least 300 passes, or 3,000,000 divided by the number of positions if larger.
- Each figure is the median over 15 separate JVMs (5 for 525,600 positions).
- The warmed-up figures for 525,600 positions on 2 processors come from a later run on the same day, with the same harness and method.
- The 2-processor runs used `-XX:ActiveProcessorCount=2`, which changes how many processors the JVM assumes but does not pin it to two cores.

## From Java 8 to Java 25

Before the migration, the project targeted Java 8 and used a Gradle 4.7 wrapper. It was moved to Java 25 in stages:

| Stage | Gradle | Main changes |
|-------|--------|--------------|
| Java 8 → 11 | 4.7 → 8.14.9 | Added the OpenRewrite plugin (`Java8toJava11` recipe). Replaced the removed `compile`/`testCompile` configurations with `implementation`/`testImplementation`. Updated the SonarQube plugin and removed CircleCI. |
| Quality gates | 8.14.9 | Replaced SonarQube with PMD and JaCoCo checks requiring 90% line and branch coverage. Resolved or suppressed PMD findings and chained the causes of factory exceptions. |
| Java 11 → 21 | 8.14.9 | Switched to a Java toolchain and the `UpgradeToJava21` recipe. Adopted pattern matching for `instanceof`, `getFirst()` and `@Serial`. Moved repositories to `settings.gradle`, upgraded JUnit to 4.13.2 and removed the JetBrains annotations. |
| Java 21 → 25 | 8.14.9 → 9.9.4 | Raised the toolchain and release target, switched to the `UpgradeToJava25` recipe and upgraded the Gradle wrapper. No source changes were needed. |

The OpenRewrite plugin was only a migration aid and was removed once the project reached Java 25.

### OpenRewrite setup used for the migration

To run the recipes again, add the following to `build.gradle`. The `plugins` entry goes inside the existing `plugins` block:

```groovy
plugins {
    id 'org.openrewrite.rewrite' version '7.39.0'
}

rewrite {
    activeRecipe('org.openrewrite.java.migrate.UpgradeToJava25')
}

dependencies {
    rewrite 'org.openrewrite.recipe:rewrite-migrate-java:3.42.0'
}
```

The stages above used `Java8toJava11`, `UpgradeToJava21` and `UpgradeToJava25` in turn as the active recipe. Both artifacts resolve from the public repositories without credentials.

```bash
./gradlew rewriteDryRun   # preview: writes build/reports/rewrite/rewrite.patch if there are changes
./gradlew rewriteRun      # applies the changes to the sources
```

When migrating from the Java 8 baseline, upgrade the Gradle wrapper first: this project added the plugin together with Gradle 8.14.9 and never ran it on Gradle 4.7. Review the changes and run `./gradlew check` after each stage.
