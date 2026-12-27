package com.github.guillesup.fnacsp.facade;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.zone.ZoneRulesException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SunPositionTest {

    private static final String ZONE_ID = "Europe/Rome";
    private static final double LONGITUDE = 0.21787;
    private static final double LATITUDE = 0.73117;
    private static final double PRESSURE = 1.0;
    private static final double TEMPERATURE = 20.0;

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

    @Test
    void unknownZoneIdIsRejectedByTheConstructor() {
        assertThrows(ZoneRulesException.class,
                () -> new SunPosition("Europe/Nowhere", LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE));
    }

    @Test
    void currentTimeConstructorKeepsItsArguments() {
        SunPosition sp = new SunPosition(ZONE_ID, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);

        assertEquals(ZoneId.of(ZONE_ID), sp.getZonedDateTime().getZone());
        assertEquals(LONGITUDE, sp.getLongitude(), 0.0);
        assertEquals(LATITUDE, sp.getLatitude(), 0.0);
        assertEquals(PRESSURE, sp.getPressure(), 0.0);
        assertEquals(TEMPERATURE, sp.getTemperature(), 0.0);
    }

    @Test
    void currentTimeConstructorUsesAlgorithmFive() {
        SunPosition sp = new SunPosition(ZONE_ID, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);
        SunPosition explicit = new SunPosition("AlgorithmFive", sp.getZonedDateTime(), LONGITUDE, LATITUDE,
                PRESSURE, TEMPERATURE);

        sp.compute();
        explicit.compute();

        assertEquals(explicit.getZenith(), sp.getZenith(), 0.0);
        assertEquals(explicit.getAzimuth(), sp.getAzimuth(), 0.0);
        assertEquals(explicit.getRightAscension(), sp.getRightAscension(), 0.0);
        assertEquals(explicit.getDeclination(), sp.getDeclination(), 0.0);
        assertEquals(explicit.getHourAngle(), sp.getHourAngle(), 0.0);
        assertEquals(explicit.getTimeOfDay(), sp.getTimeOfDay());
    }

    @Test
    void nightPositionComputesExpectedAnglesAndTimeOfDay() {
        ZonedDateTime time = ZonedDateTime.of(2020, 1, 25, 1, 0, 0, 0, ZoneId.of(ZONE_ID));
        SunPosition sp = new SunPosition("AlgorithmFive", time, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);
        sp.compute();

        double delta = 2.0E-5;
        assertEquals("Night", sp.getTimeOfDay());
        assertEquals(2.7205, sp.getZenith(), delta);
        assertEquals(-2.75172, sp.getAzimuth(), delta);
        assertEquals(5.3545, sp.getRightAscension(), delta);
        assertEquals(-0.334134, sp.getDeclination(), delta);
        assertEquals(-9.25957, sp.getHourAngle(), delta);
    }

    @Test
    void printingOutput() {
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
        ZonedDateTime time = ZonedDateTime.of(2020, 1, 25, 17, 0, 0, 0, ZoneId.of(ZONE_ID));
        SunPosition sp = new SunPosition("AlgorithmFive", time, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);
        sp.compute();

        assertEquals(expected, sp.toString());
    }
}
