package com.github.guillesup.fnacsp.template.algorithms;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class AlgorithmThreeTest extends AlgorithmTest {

    private static final String UTC = "UTC";

    public AlgorithmThreeTest(String zoneId, double hour, int day, int month, int year, double longitude, double latitude,
                              double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                              double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        super(AlgorithmThree.class.getSimpleName(), zoneId, hour, day, month, year, longitude, latitude, pressure, temperature,
                expectedZenith, expectedAzimuth, expectedRightAscension, expectedDeclination, expectedHourAngle);
    }

    /**
     * The expected values come from Algorithm3() in the C++ original,
     * src/test/resources/Sun_position_algorithms.h, not from the Java port. To add a row, run it with
     * UT set to the hour in UTC and Dt = 96.4 + 0.567 * (year - 2061).
     */
    @Parameterized.Parameters(name = "{0} {4,number,#}-{3}-{2} {1}h lon={5} lat={6}")
    public static Collection<Object[]> data() {
        Object[][] rows = {
                romeOn25January2020(0, 2.72049, -2.75167, 5.35455, -0.33413, -9.25955),
                romeOn25January2020(1, 2.60413, -2.27179, 5.35531, -0.333954, -8.99779),
                romeOn25January2020(2, 2.43683, -1.95561, 5.35607, -0.333778, -8.73603),
                romeOn25January2020(3, 2.24916, -1.72942, 5.35683, -0.333601, -8.47428),
                romeOn25January2020(4, 2.05488, -1.5457, 5.35759, -0.333424, -8.21252),
                romeOn25January2020(5, 1.86131, -1.37912, 5.35835, -0.333247, -7.95076),
                romeOn25January2020(6, 1.67381, -1.21444, 5.35911, -0.33307, -7.68901),
                romeOn25January2020(7, 1.49469, -1.04048, 5.35987, -0.332893, -7.42725),
                romeOn25January2020(8, 1.33868, -0.847718, 5.36063, -0.332715, -7.16549),
                romeOn25January2020(9, 1.20777, -0.628327, 5.36139, -0.332538, -6.90374),
                romeOn25January2020(10, 1.11357, -0.378828, 5.36215, -0.33236, -6.64198),
                romeOn25January2020(11, 1.06666, -0.104767, 5.36291, -0.332182, -6.38022),
                romeOn25January2020(12, 1.07355, 0.17726, 5.36367, -0.332004, -6.11847),
                romeOn25January2020(13, 1.13323, 0.446337, 5.36443, -0.331825, -5.85671),
                romeOn25January2020(14, 1.23774, 0.688413, 5.36519, -0.331647, -5.59495),
                romeOn25January2020(15, 1.37612, 0.900656, 5.36595, -0.331468, -5.33319),
                romeOn25January2020(16, 1.53559, 1.08806, 5.36671, -0.331289, -5.07144),
                romeOn25January2020(17, 1.72009, 1.25902, 5.36746, -0.33111, -4.80968),
                romeOn25January2020(18, 1.9095, 1.42345, 5.36822, -0.330931, -4.54792),
                romeOn25January2020(19, 2.10361, 1.59327, 5.36898, -0.330751, -4.28616),
                romeOn25January2020(20, 2.29675, 1.78561, 5.36974, -0.330572, -4.02441),
                romeOn25January2020(21, 2.48044, 2.03004, 5.3705, -0.330392, -3.76265),
                romeOn25January2020(22, 2.63775, 2.3816, 5.37126, -0.330212, -3.50089),
                romeOn25January2020(23, 2.73198, 2.90816, 5.37201, -0.330032, -3.23913),

                // Time zone conversion: 1h in Rome is 0h UTC
                {"Europe/Rome", 1, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 2.72049, -2.75167, 5.35455, -0.33413, -9.25955},
                // Fractional hour
                {UTC, 13.5, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 1.18055, 0.571171, 5.36481, -0.331736, -5.72583},
                // atan2 gives a non-negative right ascension
                {UTC, 10, 15, 6, 2020, 0.21787, 0.73117, 1, 20, 0.413257, -0.766351, 1.47122, 0.407237, -6.59143},
                // After 2060, where t is positive
                {UTC, 11, 15, 11, 2080, 0.21787, 0.73117, 1, 20, 1.05839, 0.0249697, 4.04258, -0.327479, 0.02299},
                // Southern hemisphere, other pressure and temperature, sun above the horizon
                {UTC, 2, 15, 6, 2020, 2.6391, -0.5912, 0.9, 35, 0.99803, 3.12095, 1.46517, 0.40701, -6.26429}
        };

        return Arrays.asList(rows);
    }

    private static Object[] romeOn25January2020(double hour, double zenith, double azimuth, double rightAscension,
                                                double declination, double hourAngle) {
        return new Object[]{UTC, hour, 25, 1, 2020, 0.21787, 0.73117, 1, 20,
                zenith, azimuth, rightAscension, declination, hourAngle};
    }
}
