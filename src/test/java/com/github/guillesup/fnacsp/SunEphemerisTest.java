package com.github.guillesup.fnacsp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.util.DefaultLocale;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SunEphemerisTest {

    private static final ZoneId ROME = ZoneId.of("Europe/Rome");
    private static final Site SITE = new Site(0.21787, 0.73117, 1.0, 20.0);
    private static final double DELTA = 2.0E-5;

    // The expected values come from Algorithm5() in the C++ original,
    // src/test/resources/Sun_position_algorithms.h, not from the Java port, with Dt = 96.4 + 0.567 * (year - 2061).
    // 01:00 in Rome is 00:00 UTC, so the first value is for UT = 0.
    private final ZonedDateTime start = ZonedDateTime.of(2020, 1, 25, 1, 0, 0, 0, ROME);
    private final ZonedDateTime end = start.plusDays(1);
    private final double[] expectedZenith = {
            2.7205, 2.60415, 2.43685, 2.24918, 2.0549, 1.86133, 1.67383, 1.49471, 1.3387, 1.20778, 1.11358, 1.06666,
            1.07355, 1.13323, 1.23773, 1.3761, 1.53557, 1.72007, 1.90948, 2.10359, 2.29672, 2.48042, 2.63773, 2.73198
    };
    private final double[] expectedAzimuth = {
            -2.75172, -2.27183, -1.95563, -1.72944, -1.54571, -1.37913, -1.21446, -1.0405, -0.847738, -0.628351,
            -0.378856, -0.104799, 0.177228, 0.446306, 0.688385, 0.900631, 1.08803, 1.259, 1.42343, 1.59325, 1.78559,
            2.03, 2.38154, 2.90808
    };
    private final double[] expectedRightAscension = {
            5.3545, 5.35526, 5.35602, 5.35678, 5.35755, 5.35831, 5.35907, 5.35983, 5.36059, 5.36135, 5.36211, 5.36286,
            5.36362, 5.36438, 5.36514, 5.3659, 5.36666, 5.36742, 5.36818, 5.36894, 5.3697, 5.37046, 5.37121, 5.37197
    };
    private final double[] expectedDeclination = {
            -0.334134, -0.333958, -0.333781, -0.333605, -0.333428, -0.333251, -0.333074, -0.332896, -0.332719, -0.332541,
            -0.332363, -0.332185, -0.332007, -0.331828, -0.33165, -0.331471, -0.331292, -0.331113, -0.330933, -0.330754,
            -0.330574, -0.330394, -0.330214, -0.330034
    };
    // These values pin the actual range [-3PI, PI]
    private final double[] expectedHourAngle = {
            -9.25957, -8.99782, -8.73606, -8.4743, -8.21255, -7.95079, -7.68904, -7.42728, -7.16552, -6.90377, -6.64201,
            -6.38025, -6.1185, -5.85674, -5.59498, -5.33323, -5.07147, -4.80971, -4.54795, -4.2862, -4.02444, -3.76268,
            -3.50092, -3.23916
    };

    private SunEphemeris ephemeris;

    @BeforeEach
    void createEphemeris() {
        ephemeris = hourlyEphemeris(start, end);
    }

    private SunEphemeris hourlyEphemeris(ZonedDateTime from, ZonedDateTime to) {
        return SunEphemeris.compute(Algorithm.FIVE, ChronoUnit.HOURS, from, to, SITE);
    }

    @Test
    void compareZenith() {
        assertArrayEquals(expectedZenith, ephemeris.positions().stream().mapToDouble(SunPosition::zenith).toArray(),
                DELTA);
    }

    @Test
    void compareAzimuth() {
        assertArrayEquals(expectedAzimuth, ephemeris.positions().stream().mapToDouble(SunPosition::azimuth).toArray(),
                DELTA);
    }

    @Test
    void compareRightAscension() {
        assertArrayEquals(expectedRightAscension,
                ephemeris.positions().stream().mapToDouble(SunPosition::rightAscension).toArray(), DELTA);
    }

    @Test
    void compareDeclination() {
        assertArrayEquals(expectedDeclination,
                ephemeris.positions().stream().mapToDouble(SunPosition::declination).toArray(), DELTA);
    }

    @Test
    void compareHourAngle() {
        assertArrayEquals(expectedHourAngle,
                ephemeris.positions().stream().mapToDouble(SunPosition::hourAngle).toArray(), DELTA);
    }

    @Test
    void timeIntervalIsHourlyAndExcludesTheEnd() {
        List<SunPosition> positions = ephemeris.positions();

        assertEquals(24, positions.size());
        for (int i = 0; i < positions.size(); i++) {
            assertEquals(start.plusHours(i), positions.get(i).zonedDateTime());
        }
    }

    @Test
    void timeOfDayIsDaytimeOnlyWhileTheSunIsUp() {
        String[] expectedTimeOfDay = new String[24];
        Arrays.fill(expectedTimeOfDay, "Night");
        Arrays.fill(expectedTimeOfDay, 7, 17, "Daytime"); // 08:00 to 17:00 in Rome

        assertArrayEquals(expectedTimeOfDay,
                ephemeris.positions().stream().map(SunPosition::timeOfDay).toArray(String[]::new));
    }

    @Test
    void todayStartsAtMidnightInOneMinuteSteps() {
        List<SunPosition> positions = SunEphemeris.today(ROME, SITE).positions();
        ZonedDateTime first = positions.getFirst().zonedDateTime();
        ZonedDateTime last = positions.getLast().zonedDateTime();

        assertEquals(ROME, first.getZone());
        assertEquals(LocalTime.MIDNIGHT, first.toLocalTime());
        assertEquals(first.plusMinutes(1), positions.get(1).zonedDateTime());
        // the last minute of the day, however long the day is
        assertEquals(first.toLocalDate().plusDays(1).atStartOfDay(ROME), last.plusMinutes(1));
    }

    @Test
    void whenDaylightSavingSkipsMidnight_ShouldStopAtTheNextMidnight() {
        // on 8 March 2020 the clocks in Havana went from 00:00 to 01:00
        ZoneId havana = ZoneId.of("America/Havana");
        List<SunPosition> positions = SunEphemeris.forDay(LocalDate.of(2020, 3, 8), havana, SITE).positions();

        assertEquals(23 * 60, positions.size());
        assertEquals(ZonedDateTime.of(2020, 3, 8, 23, 59, 0, 0, havana), positions.getLast().zonedDateTime());
    }

    @Test
    void whenTheIntervalIsEmpty_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> hourlyEphemeris(start, start));
    }

    @Test
    void whenTheIntervalIsReversed_ShouldThrow() {
        // less than one step, so only the explicit check can reject it
        assertThrows(IllegalArgumentException.class, () -> hourlyEphemeris(start.plusMinutes(30), start));
    }

    @Test
    void whenStartAndEndAreTheSameInstantInDifferentZones_ShouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> hourlyEphemeris(start, start.withZoneSameInstant(ZoneOffset.UTC)));
    }

    @Test
    void whenIntervalIsShorterThanOneStep_ShouldHaveSinglePosition() {
        SunEphemeris single = hourlyEphemeris(start, start.plusMinutes(30));

        assertEquals(List.of(start), single.positions().stream().map(SunPosition::zonedDateTime).toList());
    }

    @Test
    void whenStartIsOutOfRange_ShouldFailBeforeBuildingSeries() {
        ZonedDateTime outOfRangeStart = ZonedDateTime.of(2009, 12, 31, 23, 59, 0, 0, ZoneOffset.UTC);
        ZonedDateTime farEnd = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

        assertThrows(IllegalArgumentException.class,
                () -> SunEphemeris.compute(Algorithm.FIVE, ChronoUnit.SECONDS, outOfRangeStart, farEnd, SITE));
    }

    @Test
    void siteReturnsConfiguredSite() {
        assertEquals(SITE, ephemeris.site());
    }

    @Test
    // toString() formats numbers and month names with the default locale
    @DefaultLocale("en-US")
    void printingOutput() {
        String expectedOutput = String.join(System.lineSeparator(),
                "Sun Ephemeris for Europe/Rome at Long. 0.217870 and Lat. 0.731170 on January 25 of 2020",
                "",
                "Time       Zenith     Azimuth    Right Asc.    Declination     Hour Angle    Pres.    Temp.      ToD",
                "17:00:00    1.536       1.088       5.367         -0.331         -5.071       1.0      20.0   Daytime",
                "18:00:00    1.720       1.259       5.367         -0.331         -4.810       1.0      20.0     Night",
                "",
                "* angles in radians (rad)",
                "* Pressure in atmospheres (atm)",
                "* Temperature in Celsius degrees (°C)",
                "* ToD stands for \"Time of Day\"",
                "");
        ephemeris = hourlyEphemeris(start.plusHours(16), start.plusHours(18));

        assertEquals(expectedOutput, ephemeris.toString());
    }
}
