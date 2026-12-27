package com.github.guillesup.fnacsp.template.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PressureTest {

    @Test
    void whenPressureBelowItsMin_ShouldThrowPressureException() {
        assertThrows(EntityException.class, () -> new Pressure(Math.nextDown(Pressure.MIN_PRESS_IN_ATM)));
    }

    @Test
    void whenPressureAboveItsMax_ShouldThrowIllegalArgumentException() {
        assertThrows(EntityException.class, () -> new Pressure(Math.nextUp(Pressure.MAX_PRESS_IN_ATM)));
    }

    @Test
    void whenPressureIsWithinRange_ShouldKeepIt() {
        assertKept(Pressure.MIN_PRESS_IN_ATM);
        assertKept(1.0);
        assertKept(Pressure.MAX_PRESS_IN_ATM);
    }

    @Test
    void whenPressureIsNaN_ShouldThrowPressureException() {
        assertThrows(EntityException.class, () -> new Pressure(Double.NaN));
    }

    private static void assertKept(double pressure) {
        assertEquals(pressure, new Pressure(pressure).getT(), 0.0);
    }
}
