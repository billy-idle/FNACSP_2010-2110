package com.github.guillesup.fnacsp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlgorithmConventionalRangeTest {

    private static final double DELTA = 1.0E-12;
    private static final long POSITIVE_ZERO_BITS = Double.doubleToRawLongBits(0.0);

    @Test
    void inRangeValuesAreReturnedUnchanged() {
        assertEquals(0.0, Algorithm.toConventionalRange(0.0));
        assertEquals(1.5, Algorithm.toConventionalRange(1.5));
        assertEquals(Algorithm.PI, Algorithm.toConventionalRange(Algorithm.PI));
    }

    @Test
    void positiveTurnsAreReduced() {
        assertEquals(0.0, Algorithm.toConventionalRange(Algorithm.PI2));
        assertEquals(0.5, Algorithm.toConventionalRange(3.0 * Algorithm.PI2 + 0.5), DELTA);
    }

    @Test
    void negativeValuesAreShiftedIntoRange() {
        double expected = Algorithm.PI2 - 0.5;
        assertEquals(expected, Algorithm.toConventionalRange(-0.5), DELTA);
        assertEquals(expected, Algorithm.toConventionalRange(-3.0 * Algorithm.PI2 - 0.5), DELTA);
    }

    @Test
    void negativeZeroAndExactNegativeTurnReturnPositiveZero() {
        assertEquals(POSITIVE_ZERO_BITS, Double.doubleToRawLongBits(Algorithm.toConventionalRange(-0.0)));
        assertEquals(POSITIVE_ZERO_BITS, Double.doubleToRawLongBits(Algorithm.toConventionalRange(-Algorithm.PI2)));
    }

    @Test
    void tinyNegativeStaysInRange() {
        assertEquals(Algorithm.PI2, Algorithm.toConventionalRange(-1.0E-300));
    }
}
