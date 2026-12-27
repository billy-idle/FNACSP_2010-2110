package com.github.guillesup.fnacsp.template.algorithms;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class AlgorithmFourTest extends AlgorithmTest {

    private static final String UTC = "UTC";

    public AlgorithmFourTest(String zoneId, double hour, int day, int month, int year, double longitude, double latitude,
                             double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                             double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        super(AlgorithmFour.class.getSimpleName(), zoneId, hour, day, month, year, longitude, latitude, pressure, temperature,
                expectedZenith, expectedAzimuth, expectedRightAscension, expectedDeclination, expectedHourAngle);
    }

    @Parameterized.Parameters(name = "{0} {4,number,#}-{3}-{2} {1}h lon={5} lat={6}")
    public static Collection<Object[]> data() {
        Object[][] rows = {
                romeOn25January2020(0, 2.7205, -2.75164, 5.35447, -0.334143, -9.25954),
                romeOn25January2020(1, 2.60414, -2.27176, 5.35523, -0.333966, -8.99778),
                romeOn25January2020(2, 2.43683, -1.95558, 5.35599, -0.33379, -8.73602),
                romeOn25January2020(3, 2.24916, -1.7294, 5.35675, -0.333613, -8.47427),
                romeOn25January2020(4, 2.05488, -1.54568, 5.35751, -0.333437, -8.21251),
                romeOn25January2020(5, 1.86131, -1.3791, 5.35827, -0.33326, -7.95075),
                romeOn25January2020(6, 1.67381, -1.21443, 5.35903, -0.333083, -7.689),
                romeOn25January2020(7, 1.49469, -1.04047, 5.35979, -0.332905, -7.42724),
                romeOn25January2020(8, 1.33869, -0.847702, 5.36055, -0.332728, -7.16548),
                romeOn25January2020(9, 1.20777, -0.628311, 5.36131, -0.33255, -6.90373),
                romeOn25January2020(10, 1.11358, -0.378814, 5.36207, -0.332372, -6.64197),
                romeOn25January2020(11, 1.06667, -0.104755, 5.36282, -0.332194, -6.38021),
                romeOn25January2020(12, 1.07357, 0.177269, 5.36358, -0.332016, -6.11846),
                romeOn25January2020(13, 1.13325, 0.446342, 5.36434, -0.331838, -5.8567),
                romeOn25January2020(14, 1.23776, 0.688416, 5.3651, -0.331659, -5.59494),
                romeOn25January2020(15, 1.37613, 0.900656, 5.36586, -0.33148, -5.33318),
                romeOn25January2020(16, 1.53561, 1.08805, 5.36662, -0.331302, -5.07143),
                romeOn25January2020(17, 1.72011, 1.25902, 5.36738, -0.331123, -4.80967),
                romeOn25January2020(18, 1.90952, 1.42345, 5.36814, -0.330943, -4.54791),
                romeOn25January2020(19, 2.10363, 1.59327, 5.3689, -0.330764, -4.28615),
                romeOn25January2020(20, 2.29676, 1.78561, 5.36965, -0.330584, -4.02439),
                romeOn25January2020(21, 2.48046, 2.03004, 5.37041, -0.330405, -3.76264),
                romeOn25January2020(22, 2.63776, 2.3816, 5.37117, -0.330225, -3.50088),
                romeOn25January2020(23, 2.732, 2.90817, 5.37193, -0.330044, -3.23912),

                // Time zone conversion: 1h in Rome is 0h UTC
                {"Europe/Rome", 1, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 2.7205, -2.75164, 5.35447, -0.334143, -9.25954},
                // Fractional hour
                {UTC, 13.5, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 1.18056, 0.571175, 5.36472, -0.331748, -5.72582},
                // atan2 gives a non-negative right ascension
                {UTC, 10, 15, 6, 2020, 0.21787, 0.73117, 1, 20, 0.413255, -0.766316, 1.47113, 0.40723, -6.59142},
                // After 2060, where t is positive
                {UTC, 11, 15, 11, 2080, 0.21787, 0.73117, 1, 20, 1.05843, 0.0249788, 4.04258, -0.327514, 0.0229991},
                // Southern hemisphere, other pressure and temperature, sun above the horizon
                {UTC, 2, 15, 6, 2020, 2.6391, -0.5912, 0.9, 35, 0.998024, 3.12093, 1.46508, 0.407004, -6.26428}
        };

        return Arrays.asList(rows);
    }

    private static Object[] romeOn25January2020(double hour, double zenith, double azimuth, double rightAscension,
                                                double declination, double hourAngle) {
        return new Object[]{UTC, hour, 25, 1, 2020, 0.21787, 0.73117, 1, 20,
                zenith, azimuth, rightAscension, declination, hourAngle};
    }
}
