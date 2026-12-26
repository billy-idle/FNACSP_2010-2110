package com.github.guillesup.fnacsp.template.entities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PressureTest {

    @Test(expected = EntityException.class)
    public void whenPressureBelowItsMin_ShouldThrowPressureException() {
        new Pressure(Math.nextDown(Pressure.MIN_PRESS_IN_ATM));
    }

    @Test(expected = EntityException.class)
    public void whenPressureAboveItsMax_ShouldThrowIllegalArgumentException() {
        new Pressure(Math.nextUp(Pressure.MAX_PRESS_IN_ATM));
    }

    @Test
    public void whenPressureIsWithinRange_ShouldKeepIt() {
        for (double pressure : new double[]{Pressure.MIN_PRESS_IN_ATM, 1.0, Pressure.MAX_PRESS_IN_ATM}) {
            assertEquals(pressure, new Pressure(pressure).getT(), 0.0);
        }
    }

    @Test(expected = EntityException.class)
    public void whenPressureIsNaN_ShouldThrowPressureException() {
        new Pressure(Double.NaN);
    }
}
