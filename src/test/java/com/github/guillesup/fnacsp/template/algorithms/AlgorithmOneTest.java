package com.github.guillesup.fnacsp.template.algorithms;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class AlgorithmOneTest extends AlgorithmTest {

    private static final String UTC = "UTC";

    public AlgorithmOneTest(String zoneId, double hour, int day, int month, int year, double longitude, double latitude,
                            double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                            double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        super(AlgorithmOne.class.getSimpleName(), zoneId, hour, day, month, year, longitude, latitude, pressure, temperature,
                expectedZenith, expectedAzimuth, expectedRightAscension, expectedDeclination, expectedHourAngle);
    }

    /**
     * The expected values come from Algorithm1() in the C++ original,
     * src/test/resources/Sun_position_algorithms.h, with Dt = 96.4 + 0.567 * (year - 2061)
     * and negative RightAscension shifted by +PI2 into [0, 2PI).
     */
    @Parameterized.Parameters(name = "{0} {4,number,#}-{3}-{2} {1}h lon={5} lat={6}")
    public static Collection<Object[]> data() {
        Object[][] rows = {
                romeOn25January2020(0, 2.72042, -2.74575, 5.352071, -0.334789, -9.25708),
                romeOn25January2020(1, 2.60326, -2.26739, 5.352833, -0.33462, -8.99533),
                romeOn25January2020(2, 2.43559, -1.9524, 5.353596, -0.33445, -8.73357),
                romeOn25January2020(3, 2.24778, -1.72687, 5.354358, -0.33428, -8.47182),
                romeOn25January2020(4, 2.05348, -1.54347, 5.355120, -0.33411, -8.21006),
                romeOn25January2020(5, 1.85995, -1.37702, 5.355882, -0.33394, -7.94831),
                romeOn25January2020(6, 1.67257, -1.21235, 5.356644, -0.333769, -7.68656),
                romeOn25January2020(7, 1.49366, -1.0383, 5.357406, -0.333599, -7.4248),
                romeOn25January2020(8, 1.3379, -0.845367, 5.358168, -0.333428, -7.16305),
                romeOn25January2020(9, 1.20734, -0.625778, 5.358930, -0.333257, -6.90129),
                romeOn25January2020(10, 1.11359, -0.376131, 5.359692, -0.333086, -6.63954),
                romeOn25January2020(11, 1.0672, -0.102074, 5.360453, -0.332915, -6.37778),
                romeOn25January2020(12, 1.07461, 0.179739, 5.361215, -0.332743, -6.11603),
                romeOn25January2020(13, 1.13472, 0.448445, 5.361976, -0.332572, -5.85427),
                romeOn25January2020(14, 1.23954, 0.690121, 5.362737, -0.3324, -5.59252),
                romeOn25January2020(15, 1.37812, 0.902021, 5.363498, -0.332228, -5.33076),
                romeOn25January2020(16, 1.53759, 1.08917, 5.364260, -0.332056, -5.06901),
                romeOn25January2020(17, 1.72232, 1.25997, 5.365021, -0.331883, -4.80725),
                romeOn25January2020(18, 1.91178, 1.42433, 5.365782, -0.331711, -4.5455),
                romeOn25January2020(19, 2.1059, 1.5942, 5.366542, -0.331538, -4.28374),
                romeOn25January2020(20, 2.29901, 1.78676, 5.367303, -0.331365, -4.02199),
                romeOn25January2020(21, 2.48262, 2.03176, 5.368064, -0.331192, -3.76023),
                romeOn25January2020(22, 2.63966, 2.38468, 5.368825, -0.331019, -3.49847),
                romeOn25January2020(23, 2.7332, 2.91343, 5.369585, -0.330846, -3.23672),

                // Time zone conversion: 1h in Rome is 0h UTC
                {"Europe/Rome", 1, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 2.72042, -2.74575, 5.35207, -0.334789, -9.25708},
                // Fractional hour
                {UTC, 13.5, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 1.18221, 0.573076, 5.36236, -0.332486, -5.72339},
                // Near 2060, where shifting the right ascension too early moves the hour angle by -PI2
                {UTC, 12, 31, 12, 2059, 0.21787, 0.73117, 1, 20, 1.14643, 0.208462, 4.89743, -0.399847, 0.206263},
                // Summer date
                {UTC, 10, 15, 6, 2020, 0.21787, 0.73117, 1, 20, 0.415628, -0.762475, 1.47124, 0.404398, -6.59147},
                // After 2060, where t and the unshifted right ascension are positive
                {UTC, 11, 15, 11, 2080, 0.21787, 0.73117, 1, 20, 1.05937, 0.0228597, 4.04452, -0.328491, 0.0210661},
                // Southern hemisphere, other pressure and temperature, sun above the horizon
                {UTC, 2, 15, 6, 2020, 2.6391, -0.5912, 0.9, 35, 0.99521, 3.12093, 1.46519, 0.404188, -6.26433}
        };

        return Arrays.asList(rows);
    }

    private static Object[] romeOn25January2020(double hour, double zenith, double azimuth, double rightAscension,
                                                double declination, double hourAngle) {
        return new Object[]{UTC, hour, 25, 1, 2020, 0.21787, 0.73117, 1, 20,
                zenith, azimuth, rightAscension, declination, hourAngle};
    }
}
