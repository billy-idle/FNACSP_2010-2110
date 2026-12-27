package com.github.guillesup.fnacsp.template.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TemperatureTest {

    @Test
    void whenTemperatureBelowItsMin_ShouldThrowTemperatureException() {
        assertThrows(EntityException.class, () -> new Temperature(Math.nextDown(Temperature.MIN_TEMP_CELSIUS)));
    }

    @Test
    void whenTemperatureAboveItsMax_ShouldThrowTemperatureException() {
        assertThrows(EntityException.class, () -> new Temperature(Math.nextUp(Temperature.MAX_TEMP_CELSIUS)));
    }

    @Test
    void whenTemperatureIsWithinRange_ShouldKeepIt() {
        assertKept(Temperature.MIN_TEMP_CELSIUS);
        assertKept(20.0);
        assertKept(Temperature.MAX_TEMP_CELSIUS);
    }

    @Test
    void whenTemperatureIsNaN_ShouldThrowTemperatureException() {
        assertThrows(EntityException.class, () -> new Temperature(Double.NaN));
    }

    private static void assertKept(double temperature) {
        assertEquals(temperature, new Temperature(temperature).getT(), 0.0);
    }
}
