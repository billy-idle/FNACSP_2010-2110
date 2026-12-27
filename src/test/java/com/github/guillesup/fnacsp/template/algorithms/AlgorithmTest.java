package com.github.guillesup.fnacsp.template.algorithms;

import com.github.guillesup.fnacsp.template.algorithms.factory.AlgorithmFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Abstract so that JUnit only runs the concrete subclasses; PER_CLASS allows @MethodSource to call an instance method
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class AlgorithmTest {

    private static final double DELTA = 2.0E-05;
    private static final String DISPLAY_NAME = "{0}";
    private static final String TEST_CASES = "testCases";

    record TestCase(String zoneId, double hour, int day, int month, int year,
                    double longitude, double latitude, double pressure, double temperature,
                    double expectedZenith, double expectedAzimuth,
                    double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        @Override
        public String toString() {
            return zoneId + " " + year + "-" + month + "-" + day + " " + hour
                    + "h lon=" + longitude + " lat=" + latitude;
        }
    }

    abstract String algorithmName();

    abstract Stream<TestCase> testCases();

    private Algorithm computeSunPosition(TestCase tc) {
        Algorithm algorithm = AlgorithmFactory.createInstance(algorithmName(),
                decimalTimeToZonedDateTime(tc), tc.longitude(), tc.latitude(), tc.pressure(), tc.temperature());
        algorithm.compute();
        return algorithm;
    }

    private static ZonedDateTime decimalTimeToZonedDateTime(TestCase tc) {
        long nanosOfDay = Math.round(tc.hour() * 3.6e12);
        return LocalDate.of(tc.year(), tc.month(), tc.day())
                .atStartOfDay().plusNanos(nanosOfDay).atZone(ZoneId.of(tc.zoneId()));
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void zenithInRange(TestCase tc) {
        assertInRange("zenith", 0, Algorithm.PI, computeSunPosition(tc).getZenith());
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void azimuthInRange(TestCase tc) {
        assertInRange("azimuth", -Algorithm.PI, Algorithm.PI, computeSunPosition(tc).getAzimuth());
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void rightAscensionInRange(TestCase tc) {
        assertInRange("rightAscension", 0, Algorithm.PI2, computeSunPosition(tc).getRightAscension());
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void declinationInRange(TestCase tc) {
        assertInRange("declination", -Algorithm.PIM, Algorithm.PIM, computeSunPosition(tc).getDeclination());
    }

    /**
     * The hour angle is not normalized to [-PI, PI]: Java's % keeps the sign, as fmod does in the C++ original,
     * so the shift in Algorithm yields values between -3PI and PI.
     */
    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void hourAngleInRange(TestCase tc) {
        assertInRange("hourAngle", -Algorithm.PI2 - Algorithm.PI, Algorithm.PI2 - Algorithm.PI,
                computeSunPosition(tc).getHourAngle());
    }

    private static void assertInRange(String angle, double leftBound, double rightBound, double value) {
        assertTrue(value >= leftBound && value <= rightBound,
                () -> angle + " " + value + " is out of range [" + leftBound + ", " + rightBound + "]");
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void zenithMatchesReference(TestCase tc) {
        assertEquals(tc.expectedZenith(), computeSunPosition(tc).getZenith(), DELTA);
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void azimuthMatchesReference(TestCase tc) {
        assertEquals(tc.expectedAzimuth(), computeSunPosition(tc).getAzimuth(), DELTA);
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void rightAscensionMatchesReference(TestCase tc) {
        assertEquals(tc.expectedRightAscension(), computeSunPosition(tc).getRightAscension(), DELTA);
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void declinationMatchesReference(TestCase tc) {
        assertEquals(tc.expectedDeclination(), computeSunPosition(tc).getDeclination(), DELTA);
    }

    @ParameterizedTest(name = DISPLAY_NAME)
    @MethodSource(TEST_CASES)
    void hourAngleMatchesReference(TestCase tc) {
        assertEquals(tc.expectedHourAngle(), computeSunPosition(tc).getHourAngle(), DELTA);
    }
}
