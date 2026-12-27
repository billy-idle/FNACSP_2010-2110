package com.github.guillesup.fnacsp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.util.DefaultLocale;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SunPositionTest {

    private static final ZoneId ROME = ZoneId.of("Europe/Rome");
    private static final Site SITE = new Site(0.21787, 0.73117, 1.0, 20.0);

    @Test
    void nowUsesGivenZoneSiteAndAlgorithmFive() {
        SunPosition sp = SunPosition.now(ROME, SITE);
        SunPosition explicit = Algorithm.FIVE.compute(sp.zonedDateTime(), SITE);

        assertEquals(ROME, sp.zonedDateTime().getZone());
        assertEquals(SITE, sp.site());
        assertEquals(explicit, sp);
    }

    @Test
    void nightPositionComputesExpectedAnglesAndTimeOfDay() {
        ZonedDateTime time = ZonedDateTime.of(2020, 1, 25, 1, 0, 0, 0, ROME);
        SunPosition sp = Algorithm.FIVE.compute(time, SITE);

        double delta = 2.0E-5;
        assertFalse(sp.isDaytime());
        assertEquals("Night", sp.timeOfDay());
        assertEquals(2.7205, sp.zenith(), delta);
        assertEquals(-2.75172, sp.azimuth(), delta);
        assertEquals(5.3545, sp.rightAscension(), delta);
        assertEquals(-0.334134, sp.declination(), delta);
        assertEquals(-9.25957, sp.hourAngle(), delta);
    }

    @Test
    // toString() formats numbers and month names with the default locale
    @DefaultLocale("en-US")
    void daytimePositionAndPrintingOutput() {
        String expected = String.join(System.lineSeparator(),
                "Sun Ephemeris for Europe/Rome at Long. 0.217870 and Lat. 0.731170 on January 25 of 2020",
                "",
                "Time       Zenith     Azimuth    Right Asc.    Declination     Hour Angle    Pres.    Temp.      ToD",
                "17:00:00    1.536       1.088       5.367         -0.331         -5.071       1.0      20.0   Daytime",
                "",
                "* angles in radians (rad)",
                "* Pressure in atmospheres (atm)",
                "* Temperature in Celsius degrees (°C)",
                "* ToD stands for \"Time of Day\"",
                "");
        ZonedDateTime time = ZonedDateTime.of(2020, 1, 25, 17, 0, 0, 0, ROME);
        SunPosition sp = Algorithm.FIVE.compute(time, SITE);

        assertTrue(sp.isDaytime());
        assertEquals("Daytime", sp.timeOfDay());
        assertEquals(expected, sp.toString());
    }

    @Test
    @DefaultLocale("de-DE")
    void printingOutputFollowsDefaultLocale() {
        String expected = String.join(System.lineSeparator(),
                "Sun Ephemeris for Europe/Rome at Long. 0,217870 and Lat. 0,731170 on Januar 25 of 2020",
                "",
                "Time       Zenith     Azimuth    Right Asc.    Declination     Hour Angle    Pres.    Temp.      ToD",
                "17:00:00    1,536       1,088       5,367         -0,331         -5,071       1,0      20,0   Daytime",
                "",
                "* angles in radians (rad)",
                "* Pressure in atmospheres (atm)",
                "* Temperature in Celsius degrees (°C)",
                "* ToD stands for \"Time of Day\"",
                "");
        ZonedDateTime time = ZonedDateTime.of(2020, 1, 25, 17, 0, 0, 0, ROME);
        SunPosition sp = Algorithm.FIVE.compute(time, SITE);

        assertEquals(expected, sp.toString());
    }

    @Test
    void formatTableThrowsOnEmptyList() {
        assertThrows(NoSuchElementException.class, () -> SunPosition.formatTable(List.of()));
    }
}
