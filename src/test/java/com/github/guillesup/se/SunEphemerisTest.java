package com.github.guillesup.se;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SunEphemerisTest {

    private static final double LONGITUDE = 0.21787;
    private static final double LATITUDE = 0.73117;
    private static final double PRESSURE = 1.0;
    private static final double TEMPERATURE = 20.0;

    private final String zoneId = "Europe/Rome";
    // The expected values come from Algorithm5() in the C++ original,
    // src/test/resources/Sun_position_algorithms.h, not from the Java port, with Dt = 96.4 + 0.567 * (year - 2061).
    // 01:00 in Rome is 00:00 UTC, so the first value is for UT = 0.
    private final ZonedDateTime start = ZonedDateTime.of(2020, 1, 25, 1, 0, 0, 0, ZoneId.of(zoneId));
    private final ZonedDateTime end = start.plusDays(1);
    private final double delta = 2.0E-5;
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
    // These values pin the current behaviour, which is outside the documented [-PI, PI] range
    private final double[] expectedHourAngle = {
            -9.25957, -8.99782, -8.73606, -8.4743, -8.21255, -7.95079, -7.68904, -7.42728, -7.16552, -6.90377, -6.64201,
            -6.38025, -6.1185, -5.85674, -5.59498, -5.33323, -5.07147, -4.80971, -4.54795, -4.2862, -4.02444, -3.76268,
            -3.50092, -3.23916
    };

    private SunEphemeris sunEphemeris;

    private Locale defaultLocale;

    // toString() formats numbers and month names with the default locale
    @BeforeEach
    void useUsLocale() {
        defaultLocale = Locale.getDefault(Locale.Category.FORMAT);
        Locale.setDefault(Locale.Category.FORMAT, Locale.US);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(Locale.Category.FORMAT, defaultLocale);
    }

    @BeforeEach
    void computeEphemeris() {
        sunEphemeris = createHourlyEphemeris(start, end);
        sunEphemeris.compute();
    }

    private SunEphemeris createHourlyEphemeris(ZonedDateTime from, ZonedDateTime to) {
        return new SunEphemeris("AlgorithmFive", ChronoUnit.HOURS, from, to, LONGITUDE, LATITUDE, PRESSURE,
                TEMPERATURE);
    }

    @Test
    void compareZenith() {
        assertArrayEquals(expectedZenith, sunEphemeris.getZenith(), delta);
    }

    @Test
    void compareAzimuth() {
        assertArrayEquals(expectedAzimuth, sunEphemeris.getAzimuth(), delta);
    }

    @Test
    void compareRightAscension() {
        assertArrayEquals(expectedRightAscension, sunEphemeris.getRightAscension(), delta);
    }

    @Test
    void compareDeclination() {
        assertArrayEquals(expectedDeclination, sunEphemeris.getDeclination(), delta);
    }

    @Test
    void compareHourAngle() {
        assertArrayEquals(expectedHourAngle, sunEphemeris.getHourAngle(), delta);
    }

    @Test
    void timeIntervalIsHourlyAndExcludesTheEnd() {
        ZonedDateTime[] timeInterval = sunEphemeris.getTimeInterval();

        assertEquals(24, timeInterval.length);
        for (int i = 0; i < timeInterval.length; i++) {
            assertEquals(start.plusHours(i), timeInterval[i]);
        }
    }

    @Test
    void timeOfDayIsDaytimeOnlyWhileTheSunIsUp() {
        String[] expectedTimeOfDay = new String[24];
        Arrays.fill(expectedTimeOfDay, "Night");
        Arrays.fill(expectedTimeOfDay, 7, 17, "Daytime"); // 08:00 to 17:00 in Rome

        assertArrayEquals(expectedTimeOfDay, sunEphemeris.getTimeOfDay());
    }

    @Test
    void defaultIntervalStartsAtMidnightInOneMinuteSteps() {
        ZonedDateTime[] timeInterval =
                new SunEphemeris(zoneId, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE).getTimeInterval();

        assertEquals(ZoneId.of(zoneId), timeInterval[0].getZone());
        assertEquals(LocalTime.MIDNIGHT, timeInterval[0].toLocalTime());
        assertEquals(timeInterval[0].plusMinutes(1), timeInterval[1]);
        // the last minute of the day, however long the day is
        assertEquals(timeInterval[0].toLocalDate().plusDays(1).atStartOfDay(ZoneId.of(zoneId)),
                timeInterval[timeInterval.length - 1].plusMinutes(1));
    }

    @Test
    void whenDaylightSavingSkipsMidnight_ShouldStopAtTheNextMidnight() {
        // on 8 March 2020 the clocks in Havana went from 00:00 to 01:00
        ZoneId havana = ZoneId.of("America/Havana");
        ZonedDateTime startOfDay = LocalDate.of(2020, 3, 8).atStartOfDay(havana);

        ZonedDateTime[] timeInterval =
                new SunEphemeris(startOfDay, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE).getTimeInterval();

        assertEquals(23 * 60, timeInterval.length);
        assertEquals(ZonedDateTime.of(2020, 3, 8, 23, 59, 0, 0, havana), timeInterval[timeInterval.length - 1]);
    }

    @Test
    void whenTheIntervalIsEmpty_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> createHourlyEphemeris(start, start));
    }

    @Test
    void whenTheIntervalIsReversed_ShouldThrow() {
        // less than one step, so only the explicit check can reject it
        assertThrows(IllegalArgumentException.class, () -> createHourlyEphemeris(start.plusMinutes(30), start));
    }

    @Test
    void whenStartAndEndAreTheSameInstantInDifferentZones_ShouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> createHourlyEphemeris(start, start.withZoneSameInstant(ZoneOffset.UTC)));
    }

    @Test
    void whenIntervalIsShorterThanOneStep_ShouldComputeSinglePosition() {
        SunEphemeris ephemeris = createHourlyEphemeris(start, start.plusMinutes(30));

        assertArrayEquals(new ZonedDateTime[]{start}, ephemeris.getTimeInterval());
    }

    @Test
    void inputGettersReturnConfiguredValues() {
        double[] expectedPressures = new double[24];
        Arrays.fill(expectedPressures, PRESSURE);
        double[] expectedTemperatures = new double[24];
        Arrays.fill(expectedTemperatures, TEMPERATURE);

        assertEquals(LONGITUDE, sunEphemeris.getLongitude(), 0.0);
        assertEquals(LATITUDE, sunEphemeris.getLatitude(), 0.0);
        assertArrayEquals(expectedPressures, sunEphemeris.getPressure(), 0.0);
        assertArrayEquals(expectedTemperatures, sunEphemeris.getTemperature(), 0.0);
    }

    @Test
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
        sunEphemeris = createHourlyEphemeris(start.plusHours(16), start.plusHours(18));
        sunEphemeris.compute();

        assertEquals(expectedOutput, sunEphemeris.toString());
    }
}
