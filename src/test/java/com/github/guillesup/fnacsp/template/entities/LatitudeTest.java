package com.github.guillesup.fnacsp.template.entities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LatitudeTest {

    @Test(expected = EntityException.class)
    public void whenLatitudeBelowItsMin_ShouldThrowLatitudeException() {
        new Latitude(Math.nextDown(Latitude.MIN_LATITUDE_RAD));
    }

    @Test(expected = EntityException.class)
    public void whenLatitudeAboveItsMax_ShouldThrowLatitudeException() {
        new Latitude(Math.nextUp(Latitude.MAX_LATITUDE_RAD));
    }

    @Test
    public void whenLatitudeIsWithinRange_ShouldKeepIt() {
        assertKept(Latitude.MIN_LATITUDE_RAD);
        assertKept(0.73117);
        assertKept(Latitude.MAX_LATITUDE_RAD);
    }

    @Test(expected = EntityException.class)
    public void whenLatitudeIsNaN_ShouldThrowLatitudeException() {
        new Latitude(Double.NaN);
    }

    private static void assertKept(double latitude) {
        assertEquals(latitude, new Latitude(latitude).getT(), 0.0);
    }
}
