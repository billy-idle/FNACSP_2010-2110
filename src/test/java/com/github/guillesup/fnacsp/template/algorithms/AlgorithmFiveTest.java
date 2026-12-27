package com.github.guillesup.fnacsp.template.algorithms;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class AlgorithmFiveTest extends AlgorithmTest {

    private static final String UTC = "UTC";

    public AlgorithmFiveTest(String zoneId, double hour, int day, int month, int year, double longitude, double latitude,
                             double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                             double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        super(AlgorithmFive.class.getSimpleName(), zoneId, hour, day, month, year, longitude, latitude, pressure, temperature,
                expectedZenith, expectedAzimuth, expectedRightAscension, expectedDeclination, expectedHourAngle);
    }

    @Parameterized.Parameters(name = "{0} {4,number,#}-{3}-{2} {1}h lon={5} lat={6}")
    public static Collection<Object[]> data() {
        Object[][] rows = {
                romeOn25January2020(0, 2.7205, -2.75172, 5.3545, -0.334134, -9.25957),
                romeOn25January2020(1, 2.60415, -2.27183, 5.35526, -0.333958, -8.99782),
                romeOn25January2020(2, 2.43685, -1.95563, 5.35602, -0.333781, -8.73606),
                romeOn25January2020(3, 2.24918, -1.72944, 5.35678, -0.333605, -8.4743),
                romeOn25January2020(4, 2.0549, -1.54571, 5.35755, -0.333428, -8.21255),
                romeOn25January2020(5, 1.86133, -1.37913, 5.35831, -0.333251, -7.95079),
                romeOn25January2020(6, 1.67383, -1.21446, 5.35907, -0.333074, -7.68904),
                romeOn25January2020(7, 1.49471, -1.0405, 5.35983, -0.332896, -7.42728),
                romeOn25January2020(8, 1.3387, -0.847738, 5.36059, -0.332719, -7.16552),
                romeOn25January2020(9, 1.20778, -0.628351, 5.36135, -0.332541, -6.90377),
                romeOn25January2020(10, 1.11358, -0.378856, 5.36211, -0.332363, -6.64201),
                romeOn25January2020(11, 1.06666, -0.104799, 5.36286, -0.332185, -6.38025),
                romeOn25January2020(12, 1.07355, 0.177228, 5.36362, -0.332007, -6.1185),
                romeOn25January2020(13, 1.13323, 0.446306, 5.36438, -0.331828, -5.85674),
                romeOn25January2020(14, 1.23773, 0.688385, 5.36514, -0.33165, -5.59498),
                romeOn25January2020(15, 1.3761, 0.900631, 5.3659, -0.331471, -5.33323),
                romeOn25January2020(16, 1.53557, 1.08803, 5.36666, -0.331292, -5.07147),
                romeOn25January2020(17, 1.72007, 1.259, 5.36742, -0.331113, -4.80971),
                romeOn25January2020(18, 1.90948, 1.42343, 5.36818, -0.330933, -4.54795),
                romeOn25January2020(19, 2.10359, 1.59325, 5.36894, -0.330754, -4.2862),
                romeOn25January2020(20, 2.29672, 1.78559, 5.3697, -0.330574, -4.02444),
                romeOn25January2020(21, 2.48042, 2.03, 5.37046, -0.330394, -3.76268),
                romeOn25January2020(22, 2.63773, 2.38154, 5.37121, -0.330214, -3.50092),
                romeOn25January2020(23, 2.73198, 2.90808, 5.37197, -0.330034, -3.23916),

                // Time zone conversion: 1h in Rome is 0h UTC
                {"Europe/Rome", 1, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 2.7205, -2.75172, 5.3545, -0.334134, -9.25957},
                // Fractional hour
                {UTC, 13.5, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 1.18054, 0.571142, 5.36476, -0.331739, -5.72586},
                // atan2 gives a non-negative right ascension
                {UTC, 10, 15, 6, 2020, 0.21787, 0.73117, 1, 20, 0.413251, -0.766299, 1.47112, 0.40723, -6.59141},
                // After 2060, where t is positive
                {UTC, 11, 15, 11, 2080, 0.21787, 0.73117, 1, 20, 1.05843, 0.0249945, 4.04256, -0.32751, 0.0230135},
                // Southern hemisphere, other pressure and temperature, sun above the horizon
                {UTC, 2, 15, 6, 2020, 2.6391, -0.5912, 0.9, 35, 0.998024, 3.12092, 1.46507, 0.407004, -6.26427}
        };

        return Arrays.asList(rows);
    }

    private static Object[] romeOn25January2020(double hour, double zenith, double azimuth, double rightAscension,
                                                double declination, double hourAngle) {
        return new Object[]{UTC, hour, 25, 1, 2020, 0.21787, 0.73117, 1, 20,
                zenith, azimuth, rightAscension, declination, hourAngle};
    }
}
