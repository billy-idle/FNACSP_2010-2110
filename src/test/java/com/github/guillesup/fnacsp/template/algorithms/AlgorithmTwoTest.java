package com.github.guillesup.fnacsp.template.algorithms;

import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class AlgorithmTwoTest extends AlgorithmTest {

    private static final String UTC = "UTC";

    public AlgorithmTwoTest(String zoneId, double hour, int day, int month, int year, double longitude, double latitude,
                            double pressure, double temperature, double expectedZenith, double expectedAzimuth,
                            double expectedRightAscension, double expectedDeclination, double expectedHourAngle) {

        super(AlgorithmTwo.class.getSimpleName(), zoneId, hour, day, month, year, longitude, latitude, pressure, temperature,
                expectedZenith, expectedAzimuth, expectedRightAscension, expectedDeclination, expectedHourAngle);
    }

    /**
     * The expected values come from Algorithm2() in the C++ original,
     * src/test/resources/Sun_position_algorithms.h, with Dt = 96.4 + 0.567 * (year - 2061)
     * and negative RightAscension shifted by +PI2 into [0, 2PI).
     */
    @Parameterized.Parameters(name = "{0} {4,number,#}-{3}-{2} {1}h lon={5} lat={6}")
    public static Collection<Object[]> data() {
        Object[][] rows = {
                romeOn25January2020(0, 2.72044, -2.75076, 5.354143, -0.334191, -9.25915),
                romeOn25January2020(1, 2.60396, -2.27114, 5.354903, -0.334015, -8.9974),
                romeOn25January2020(2, 2.4366, -1.95515, 5.355664, -0.333839, -8.73564),
                romeOn25January2020(3, 2.24891, -1.72906, 5.356425, -0.333662, -8.47388),
                romeOn25January2020(4, 2.05463, -1.54538, 5.357185, -0.333486, -8.21213),
                romeOn25January2020(5, 1.86106, -1.37882, 5.357945, -0.333309, -7.95037),
                romeOn25January2020(6, 1.67357, -1.21415, 5.358706, -0.333132, -7.68862),
                romeOn25January2020(7, 1.49449, -1.04017, 5.359466, -0.332954, -7.42686),
                romeOn25January2020(8, 1.33852, -0.847375, 5.360226, -0.332777, -7.1651),
                romeOn25January2020(9, 1.20765, -0.627947, 5.360986, -0.3326, -6.90335),
                romeOn25January2020(10, 1.11352, -0.378416, 5.361746, -0.332422, -6.64159),
                romeOn25January2020(11, 1.06669, -0.104343, 5.362505, -0.332244, -6.37983),
                romeOn25January2020(12, 1.07367, 0.177664, 5.363265, -0.332066, -6.11808),
                romeOn25January2020(13, 1.13342, 0.446694, 5.364025, -0.331887, -5.85632),
                romeOn25January2020(14, 1.23798, 0.688716, 5.364784, -0.331709, -5.59456),
                romeOn25January2020(15, 1.37639, 0.90091, 5.365543, -0.33153, -5.33281),
                romeOn25January2020(16, 1.53587, 1.08827, 5.366303, -0.331352, -5.07105),
                romeOn25January2020(17, 1.7204, 1.25922, 5.367062, -0.331173, -4.80929),
                romeOn25January2020(18, 1.90983, 1.42364, 5.367821, -0.330993, -4.54754),
                romeOn25January2020(19, 2.10394, 1.59348, 5.368580, -0.330814, -4.28578),
                romeOn25January2020(20, 2.29707, 1.78586, 5.369339, -0.330635, -4.02402),
                romeOn25January2020(21, 2.48075, 2.03039, 5.370097, -0.330455, -3.76226),
                romeOn25January2020(22, 2.638, 2.38216, 5.370856, -0.330275, -3.50051),
                romeOn25January2020(23, 2.73211, 2.90902, 5.371615, -0.330095, -3.23875),

                // Time zone conversion: 1h in Rome is 0h UTC
                {"Europe/Rome", 1, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 2.72044, -2.75076, 5.35414, -0.334191, -9.25915},
                // Fractional hour
                {UTC, 13.5, 25, 1, 2020, 0.21787, 0.73117, 1, 20, 1.18076, 0.571501, 5.3644, -0.331798, -5.72544},
                // Near 2060, where shifting the right ascension too early moves the hour angle by -PI2
                {UTC, 12, 31, 12, 2059, 0.21787, 0.73117, 1, 20, 1.14899, 0.207023, 4.89837, -0.402597, 0.205323},
                // Summer date
                {UTC, 10, 15, 6, 2020, 0.21787, 0.73117, 1, 20, 0.413558, -0.76692, 1.47159, 0.407116, -6.59182},
                // After 2060, where t and the unshifted right ascension are positive
                {UTC, 11, 15, 11, 2080, 0.21787, 0.73117, 1, 20, 1.05852, 0.0248665, 4.04268, -0.327602, 0.0228975},
                // Southern hemisphere, other pressure and temperature, sun above the horizon
                {UTC, 2, 15, 6, 2020, 2.6391, -0.5912, 0.9, 35, 0.997905, 3.12137, 1.46554, 0.406892, -6.26468}
        };

        return Arrays.asList(rows);
    }

    private static Object[] romeOn25January2020(double hour, double zenith, double azimuth, double rightAscension,
                                                double declination, double hourAngle) {
        return new Object[]{UTC, hour, 25, 1, 2020, 0.21787, 0.73117, 1, 20,
                zenith, azimuth, rightAscension, declination, hourAngle};
    }
}
