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
        for (double longitude : new double[]{Longitude.MIN_LONGITUDE_RAD, 0.21787, Longitude.MAX_LONGITUDE_RAD}) {
            assertEquals(longitude, new Longitude(longitude).getT(), 0.0);
        }
    }

    @Test(expected = EntityException.class)
    public void whenLongitudeIsNaN_ShouldThrowLongitudeException() {
        new Longitude(Double.NaN);
    }
}
