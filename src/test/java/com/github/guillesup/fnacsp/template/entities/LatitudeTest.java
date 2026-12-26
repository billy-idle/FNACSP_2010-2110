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
        for (double latitude : new double[]{Latitude.MIN_LATITUDE_RAD, 0.73117, Latitude.MAX_LATITUDE_RAD}) {
            assertEquals(latitude, new Latitude(latitude).getT(), 0.0);
        }
    }

    @Test(expected = EntityException.class)
    public void whenLatitudeIsNaN_ShouldThrowLatitudeException() {
        new Latitude(Double.NaN);
    }
}
