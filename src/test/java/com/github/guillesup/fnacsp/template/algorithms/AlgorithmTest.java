package com.github.guillesup.fnacsp.template.algorithms;

import com.github.guillesup.fnacsp.template.algorithms.factory.AlgorithmFactory;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// Abstract so that JUnit only runs the parameterized subclasses
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class AlgorithmTest {

    private static final double DELTA = 2.0E-05;

    private final String algorithmName;
    private final double longitude;
    private final double latitude;
    private final double pressure;
    private final double temperature;
    private final double hour;
    private final int day;
    private final int month;
    private final int year;
    private final String zoneId;
    private final double expectedZenith;
    private final double expectedAzimuth;
    private final double expectedRightAscension;
    private final double expectedDeclination;
    private final double expectedHourAngle;
    private Algorithm algorithm;

    AlgorithmTest(String algorithmName, String zoneId, double hour, int day, int month, int year,
                  double longitude, double latitude,
                  double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                  double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        this.algorithmName = algorithmName;
        this.zoneId = zoneId;
        this.hour = hour;
        this.day = day;
        this.month = month;
        this.year = year;
        this.longitude = longitude;
        this.latitude = latitude;
        this.pressure = pressure;
        this.temperature = temperature;
        this.expectedZenith = expectedZenith;
        this.expectedAzimuth = expectedAzimuth;
        this.expectedRightAscension = expectedRightAscension;
        this.expectedDeclination = expectedDeclination;
        this.expectedHourAngle = expectedHourAngle;
    }

    @Before
    public void computeSunPosition() {
        algorithm = AlgorithmFactory.createInstance(algorithmName, decimalTimeToZonedDateTime(),
                longitude, latitude, pressure, temperature);
        algorithm.compute();
    }

    private ZonedDateTime decimalTimeToZonedDateTime() {
        long nanosOfDay = Math.round(hour * 3.6e12);

        return LocalDate.of(year, month, day).atStartOfDay().plusNanos(nanosOfDay).atZone(ZoneId.of(zoneId));
    }

    @Test
    public void zenithInRange() {
        assertInRange("zenith", 0, Algorithm.PI, algorithm.getZenith());
    }

    @Test
    public void azimuthInRange() {
        assertInRange("azimuth", -Algorithm.PI, Algorithm.PI, algorithm.getAzimuth());
    }

    @Test
    public void rightAscensionInRange() {
        assertInRange("rightAscension", 0, Algorithm.PI2, algorithm.getRightAscension());
    }

    @Test
    public void declinationInRange() {
        assertInRange("declination", -Algorithm.PIM, Algorithm.PIM, algorithm.getDeclination());
    }

    /**
     * The hour angle is not normalized to [-PI, PI]: Java's % keeps the sign, as fmod does in the C++ original,
     * so the shift in Algorithm yields values between -3PI and PI.
     */
    @Test
    public void hourAngleInRange() {
        assertInRange("hourAngle", -Algorithm.PI2 - Algorithm.PI, Algorithm.PI2 - Algorithm.PI,
                algorithm.getHourAngle());
    }

    private void assertInRange(String angle, double leftBound, double rightBound, double value) {
        assertTrue(angle + " " + value + " is out of range [" + leftBound + ", " + rightBound + "]",
                value >= leftBound && value <= rightBound);
    }

    @Test
    public void zenithMatchesReference() {
        assertEquals(expectedZenith, algorithm.getZenith(), DELTA);
    }

    @Test
    public void azimuthMatchesReference() {
        assertEquals(expectedAzimuth, algorithm.getAzimuth(), DELTA);
    }

    @Test
    public void rightAscensionMatchesReference() {
        assertEquals(expectedRightAscension, algorithm.getRightAscension(), DELTA);
    }

    @Test
    public void declinationMatchesReference() {
        assertEquals(expectedDeclination, algorithm.getDeclination(), DELTA);
    }

    @Test
    public void hourAngleMatchesReference() {
        assertEquals(expectedHourAngle, algorithm.getHourAngle(), DELTA);
    }
}