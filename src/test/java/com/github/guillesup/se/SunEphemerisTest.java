package com.github.guillesup.se;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Locale;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class SunEphemerisTest {

    private static final double LONGITUDE = 0.21787;
    private static final double LATITUDE = 0.73117;
    private static final double PRESSURE = 1.0;
    private static final double TEMPERATURE = 20.0;

    private final String zoneId = "Europe/Rome";
    // 01:00 in Rome is 00:00 UTC, so the expected values match those of AlgorithmFiveTest
    private final ZonedDateTime start = ZonedDateTime.of(2020, 1, 25, 1, 0, 0, 0, ZoneId.of(zoneId));
    private final ZonedDateTime end = start.plusDays(1);
    private final double delta = 1.0E-4;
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

    @Before
    public void computeEphemeris() {
        sunEphemeris = createHourlyEphemeris(start, end);
        sunEphemeris.compute();
    }

    private SunEphemeris createHourlyEphemeris(ZonedDateTime from, ZonedDateTime to) {
        return new SunEphemeris("AlgorithmFive", ChronoUnit.HOURS, from, to, LONGITUDE, LATITUDE, PRESSURE,
                TEMPERATURE);
    }

    @Test
    public void compareZenith() {
        assertArrayEquals(expectedZenith, sunEphemeris.getZenith(), delta);
    }

    @Test
    public void compareAzimuth() {
        assertArrayEquals(expectedAzimuth, sunEphemeris.getAzimuth(), delta);
    }

    @Test
    public void compareRightAscension() {
        assertArrayEquals(expectedRightAscension, sunEphemeris.getRightAscension(), delta);
    }

    @Test
    public void compareDeclination() {
        assertArrayEquals(expectedDeclination, sunEphemeris.getDeclination(), delta);
    }

    @Test
    public void compareHourAngle() {
        assertArrayEquals(expectedHourAngle, sunEphemeris.getHourAngle(), delta);
    }

    @Test
    public void timeIntervalIsHourlyAndExcludesTheEnd() {
        ZonedDateTime[] timeInterval = sunEphemeris.getTimeInterval();

        assertEquals(24, timeInterval.length);
        for (int i = 0; i < timeInterval.length; i++) {
            assertEquals(start.plusHours(i), timeInterval[i]);
        }
    }

    @Test
    public void timeOfDayIsDaytimeOnlyWhileTheSunIsUp() {
        String[] expectedTimeOfDay = new String[24];
        Arrays.fill(expectedTimeOfDay, "Night");
        Arrays.fill(expectedTimeOfDay, 7, 17, "Daytime"); // 08:00 to 17:00 in Rome

        assertArrayEquals(expectedTimeOfDay, sunEphemeris.getTimeOfDay());
    }

    @Test
    public void defaultIntervalStartsAtMidnightInOneMinuteSteps() {
        ZonedDateTime[] timeInterval =
                new SunEphemeris(zoneId, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE).getTimeInterval();

        assertEquals(ZoneId.of(zoneId), timeInterval[0].getZone());
        assertEquals(LocalTime.MIDNIGHT, timeInterval[0].toLocalTime());
        assertEquals(timeInterval[0].plusMinutes(1), timeInterval[1]);
    }

    @Test
    public void printingOutput() {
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

        // toString() formats numbers and month names with the default locale
        Locale defaultLocale = Locale.getDefault(Locale.Category.FORMAT);
        Locale.setDefault(Locale.Category.FORMAT, Locale.US);
        try {
            assertEquals(expectedOutput, sunEphemeris.toString());
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, defaultLocale);
        }
    }
}
