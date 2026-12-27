package com.github.guillesup.fnacsp.template.entities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TemperatureTest {

    @Test(expected = EntityException.class)
    public void whenTemperatureBelowItsMin_ShouldThrowTemperatureException() {
        new Temperature(Math.nextDown(Temperature.MIN_TEMP_CELSIUS));
    }

    @Test(expected = EntityException.class)
    public void whenTemperatureAboveItsMax_ShouldThrowTemperatureException() {
        new Temperature(Math.nextUp(Temperature.MAX_TEMP_CELSIUS));
    }

    @Test
    public void whenTemperatureIsWithinRange_ShouldKeepIt() {
        assertKept(Temperature.MIN_TEMP_CELSIUS);
        assertKept(20.0);
        assertKept(Temperature.MAX_TEMP_CELSIUS);
    }

    @Test(expected = EntityException.class)
    public void whenTemperatureIsNaN_ShouldThrowTemperatureException() {
        new Temperature(Double.NaN);
    }

    private static void assertKept(double temperature) {
        assertEquals(temperature, new Temperature(temperature).getT(), 0.0);
    }
}
