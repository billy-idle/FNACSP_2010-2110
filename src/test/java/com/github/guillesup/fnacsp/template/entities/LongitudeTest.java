package com.github.guillesup.fnacsp.template.entities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LongitudeTest {

    @Test(expected = EntityException.class)
    public void whenLongitudeBelowItsMin_ShouldThrowLongitudeException() {
        new Longitude(Math.nextDown(Longitude.MIN_LONGITUDE_RAD));
    }

    @Test(expected = EntityException.class)
    public void whenLongitudeAboveItsMax_ShouldThrowLongitudeException() {
        new Longitude(Math.nextUp(Longitude.MAX_LONGITUDE_RAD));
    }

    @Test
    public void whenLongitudeIsWithinRange_ShouldKeepIt() {
        assertKept(Longitude.MIN_LONGITUDE_RAD);
        assertKept(0.21787);
        assertKept(Longitude.MAX_LONGITUDE_RAD);
    }

    @Test(expected = EntityException.class)
    public void whenLongitudeIsNaN_ShouldThrowLongitudeException() {
        new Longitude(Double.NaN);
    }

    private static void assertKept(double longitude) {
        assertEquals(longitude, new Longitude(longitude).getT(), 0.0);
    }
}
