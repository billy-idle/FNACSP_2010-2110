# How `Algorithm.java` works

[`Algorithm`](src/main/java/com/github/guillesup/fnacsp/Algorithm.java) is the computational core of the library. It is an enum with five constants, `ONE` to `FIVE`, one for each algorithm in Roberto Grena's paper. Given an instant and a `Site`, it returns where the sun is in the sky as a `SunPosition`. See the [README](README.md) for how to call it.

## Contents

- [Design](#design)
- [One call, start to finish](#one-call-start-to-finish)
- [Step 1: validation and time scales](#step-1-validation-and-time-scales)
- [Step 2: equatorial coordinates](#step-2-equatorial-coordinates)
- [Step 3: local coordinates](#step-3-local-coordinates)
- [Worked example](#worked-example)
- [Differences from the C++ original](#differences-from-the-c-original)

## Design

The five algorithms differ only in how they find the sun's **equatorial coordinates**. Everything before and after that step is shared, so the enum has:

- `compute`, one public method for all constants;
- `equatorial`, an abstract method that each constant implements in its own body;
- `toPosition`, one private method that turns equatorial coordinates into a `SunPosition`;
- `Equatorial`, a small record that carries the result from `equatorial` to `toPosition`.

```mermaid
classDiagram
    direction TB
    class Algorithm {
        <<enumeration>>
        +ZonedDateTime BEGINNING_TIME_INTERVAL$
        +ZonedDateTime END_TIME_INTERVAL$
        +compute(ZonedDateTime, Site) SunPosition
        ~equatorial(t, te, longitude)* Equatorial
        -toPosition(ZonedDateTime, Site, Equatorial)$ SunPosition
        ~toConventionalRange(rightAscension)$ double
    }
    class ONE {
        ~equatorial(t, te, longitude) Equatorial
    }
    class TWO {
        ~equatorial(t, te, longitude) Equatorial
    }
    class THREE {
        ~equatorial(t, te, longitude) Equatorial
    }
    class FOUR {
        ~equatorial(t, te, longitude) Equatorial
    }
    class FIVE {
        ~equatorial(t, te, longitude) Equatorial
    }
    class Equatorial {
        <<record>>
        rightAscension
        declination
        hourAngle
    }
    class Site {
        <<record>>
    }
    class SunPosition {
        <<record>>
    }

    Algorithm <|-- ONE
    Algorithm <|-- TWO
    Algorithm <|-- THREE
    Algorithm <|-- FOUR
    Algorithm <|-- FIVE
    Algorithm ..> Equatorial : passes between steps
    Algorithm ..> Site : reads
    Algorithm ..> SunPosition : creates
```

The diagram draws each constant as a subclass because that is how Java treats an enum constant with its own body.

## One call, start to finish

```mermaid
sequenceDiagram
    autonumber
    actor Caller
    participant S as Site
    participant A as Algorithm constant
    participant P as SunPosition

    Caller->>S: new Site(longitude, latitude, pressure, temperature)
    Note over S: validates its own values
    S-->>Caller: site
    Caller->>A: compute(zonedDateTime, site)
    alt instant outside 2010 to 2110
        A-->>Caller: IllegalArgumentException
    else instant in range
        A->>A: convert to UTC, derive t and te
        A->>A: equatorial(t, te, longitude)
        Note right of A: the only step that differs
        A->>A: toPosition(zonedDateTime, site, equatorial)
        A->>P: new SunPosition(...)
        P-->>A: position
        A-->>Caller: position
    end
```

## Step 1: validation and time scales

`compute` accepts instants from 2010-01-01T00:00 to 2110-01-01T00:00 UTC, both included, in any time zone. It converts the instant to UTC and derives:

| Name | Meaning | How it is computed |
|---|---|---|
| `dt` | Terrestrial Time minus Universal Time, in seconds | Estimated from the UTC year: `96.4 + 0.567 * (year - 2061)` |
| `t` | Days from 2060-01-01T00:00 UTC, in Universal Time | Nanoseconds since that instant, divided by `8.64e13` |
| `te` | The same, in Terrestrial Time | `t + 1.1574e-5 * dt` (`1.1574e-5` is about 1/86400) |

Two time scales are needed because the Earth's rotation is slightly irregular. `t` follows the rotation, so it is used for the hour angle. `te` is uniform, so it is used for the sun's place on its orbit.

The result keeps the `ZonedDateTime` you passed in, not the UTC copy.

## Step 2: equatorial coordinates

This step is the only one that each constant does in its own way, through this method:

```java
abstract Equatorial equatorial(double t, double te, double longitude);
```

It answers "where is the sun on the celestial sphere at this instant?". It has no body in the enum itself, because `ONE` to `FIVE` each supply one.

### The declaration

| Part | Meaning |
|---|---|
| `abstract` | Every constant must implement it, or the code won't compile |
| No access modifier | Package-private, so users of the library can't call it |
| `Equatorial` | The return type, a small record nested in `Algorithm` |
| `t` | Days since 2060-01-01 UTC in Universal Time, which follows the Earth's rotation |
| `te` | The same in Terrestrial Time, a uniform scale for the sun's orbital motion |
| `longitude` | The observer's longitude in radians, east of Greenwich |

Dates before 2060 give negative `t` and `te`, which covers most dates you would use today.

### Where it is called

The only call in the class is in `compute`:

```java
return toPosition(zonedDateTime, site, equatorial(t, te, site.longitude()));
```

Java runs the body belonging to the constant you called `compute` on, so `Algorithm.THREE.compute(...)` uses `THREE`'s `equatorial`. There is no `switch`. `compute` fixes the sequence of steps and leaves this one to the constant, which is the template method pattern.

### What an implementation must return

An `Equatorial` holds three angles, in radians:

- **`rightAscension`**: the sun's position along the celestial equator. It must be in [0, 2PI], usually through `toConventionalRange`.
- **`declination`**: the sun's angle north or south of that equator.
- **`hourAngle`**: how far the sun is west of the observer's meridian, unshifted. `toPosition` shifts it, so an implementation must not.

![The celestial sphere with the Earth at its centre, showing right ascension measured eastward along the celestial equator from the March equinox, hour angle measured westward along it from the observer's meridian, and declination measured from the equator up to the sun](docs/equatorial-coordinates.svg)

The figure is a sketch: the declination is drawn larger than the sun ever reaches, which is about ±23.4°.

Right ascension and declination say where the sun is among the stars, so they are the same for every observer in this model. The hour angle says where it is relative to you, and grows as the Earth turns:

```text
hourAngle = local sidereal time - rightAscension
```

Local sidereal time is how far the Earth has turned relative to the stars at your longitude. In the code it is the `1.75... + 6.30... * t + longitude` part of each hour angle line. `FOUR` and `FIVE` then add the nutation term.

`longitude` is passed in because the hour angle depends on where you are. Latitude, pressure and temperature aren't needed until `toPosition`.

### The series

All five model the yearly motion as a straight line in `te` plus sine and cosine waves (harmonics) of `wte`, an angle that completes one turn per year. Where an algorithm needs several harmonics, it calls `sin` and `cos` once and builds the rest with angle identities, for example `s2 = 2 * s1 * c1`. `THREE` and `FOUR` call `Math.sin` for each harmonic instead.

```mermaid
flowchart TD
    T["t and te"] --> Q{"Which constant?"}

    Q -->|"ONE, TWO"| D["Harmonic series give right ascension<br/>and declination directly"]
    Q -->|"THREE, FOUR, FIVE"| L["Harmonic series give<br/>ecliptic longitude"]

    L --> N{"Correct for nutation?"}
    N -->|"THREE: no"| E["Obliquity of the ecliptic"]
    N -->|"FOUR, FIVE: yes"| NC["Add deltaLambda to the longitude<br/>and a term to the obliquity"]
    NC --> E
    E --> C["Convert ecliptic to equatorial"]

    D --> H["Hour angle from t, longitude<br/>and right ascension"]
    C --> H
    H --> R["Equatorial record"]
```

| Constant | Method | Annual harmonics | Nutation | Other terms |
|---|---|---|---|---|
| `ONE` | Direct | 2 | No | None |
| `TWO` | Direct | 4 | No | None |
| `THREE` | Via ecliptic longitude | 2 | No | None |
| `FOUR` | Via ecliptic longitude | 2 | Yes | None |
| `FIVE` | Via ecliptic longitude | 3 | Yes | One term that slowly changes the first harmonic's amplitude, and seven extra sine terms |

The paper reports maximum errors from about 0.19° (`ONE`) to 0.0027° (`FIVE`).

### The ecliptic conversion (`THREE` to `FIVE`)

The **ecliptic** is the sun's apparent yearly path, tilted against the equator by the **obliquity** `epsilon`. With the ecliptic longitude `lambda`:

```text
rightAscension = atan2(sin(lambda) * cos(epsilon), cos(lambda))
declination    = asin(sin(lambda) * sin(epsilon))
```

`FOUR` and `FIVE` also correct for **nutation**, a small wobble of the Earth's axis with a period of about 18.6 years. The correction `deltaLambda` is added to `lambda`, and `0.92 * deltaLambda` to the hour angle.

### Right ascension range

Every constant returns right ascension in [0, 2PI], using `toConventionalRange`. The order matters:

- `THREE`, `FOUR` and `FIVE` reduce it **before** computing the hour angle.
- `ONE` and `TWO` compute the hour angle from the unreduced value and reduce right ascension **afterwards**. Reducing it to [0, 2PI] first would change the hour angle by 2PI for some dates near 2060. The C++ original computes the hour angle from `fmod(rightAscension, PI2)`, which keeps the sign and gives the same result once `toPosition` has shifted the hour angle.

## Step 3: local coordinates

`toPosition` converts the equatorial coordinates into what an observer sees: **zenith** (angle from straight up) and **azimuth** (compass direction).

```mermaid
flowchart TD
    IN["Equatorial record and Site"] --> H["Shift the hour angle:<br/>((H + PI) % PI2) - PI"]
    H --> E["Sine of the elevation:<br/>sin(lat) sin(dec) + cos(lat) cos(dec) cos(H)"]
    E --> P["Parallax correction gives ep"]
    H --> AZ["Azimuth from atan2"]
    P --> Q{"ep greater than 0?"}
    Q -->|"yes, sun is up"| RF["de = refraction correction<br/>from pressure and temperature"]
    Q -->|"no"| Z0["de = 0"]
    RF --> Z["zenith = PI/2 - ep - de"]
    Z0 --> Z
    Z --> OUT["SunPosition"]
    AZ --> OUT
```

- **Hour angle.** Java's `%` keeps the sign of the dividend, so the result is in (-3PI, PI), not [-PI, PI]. This matches `fmod` in the C++ original and the reference test values.
- **Cosines.** The code computes `cos(x)` as `sqrt(1 - sin(x)²)` for latitude and declination. This is safe because both lie in [-PI/2, PI/2], where the cosine is never negative.
- **Parallax.** The series describe the sun as seen from the Earth's centre. From the surface it appears slightly lower, by at most `4.26e-5` rad.
- **Azimuth.** It is measured from the **south**, positive towards the west.
- **Refraction.** The atmosphere bends light so the sun appears higher. The correction grows with pressure, shrinks with temperature, and is applied only when `ep > 0`.

## Worked example

Rome (longitude 0.21787, latitude 0.73117, 1 atm, 20 °C) on 25 January 2020 at 13:30 Europe/Rome, in radians:

| Constant | Zenith | Azimuth | Right ascension | Declination | Hour angle |
|---|---|---|---|---|---|
| `ONE` | 1.09845 | 0.31686 | 5.36160 | -0.33266 | -5.98515 |
| `TWO` | 1.09732 | 0.31494 | 5.36365 | -0.33198 | -5.98720 |
| `THREE` | 1.09717 | 0.31456 | 5.36405 | -0.33191 | -5.98759 |
| `FOUR` | 1.09719 | 0.31456 | 5.36396 | -0.33193 | -5.98758 |
| `FIVE` | 1.09717 | 0.31452 | 5.36400 | -0.33192 | -5.98762 |

The hour angle is below -PI, as described above. Adding 2PI gives about 0.30 rad: the sun is west of the meridian, early in the afternoon.

## Differences from the C++ original

The series constants match [`Sun_position_algorithms.h`](src/test/resources/Sun_position_algorithms.h). The code around them differs:

| Topic | C++ | Java |
|---|---|---|
| Time input | UT hours, day, month, year | `ZonedDateTime` in any zone |
| `t` | Calendar formula, with hours multiplied by the rounded `0.0416667` | Exact elapsed time from `java.time` |
| `dt` | Supplied by the caller | Estimated from the year |
| Validation | None | Instant checked in `compute`, the rest in `Site` |
| Right ascension in `ONE`, `TWO` | Can be negative | In [0, 2PI] |
| Short mode (`'s'`), without zenith and azimuth | Available | Not provided |
