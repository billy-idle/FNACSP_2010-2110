package com.github.guillesup.fnacsp.template.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LatitudeTest {

    @Test
    void whenLatitudeBelowItsMin_ShouldThrowLatitudeException() {
        assertThrows(EntityException.class, () -> new Latitude(Math.nextDown(Latitude.MIN_LATITUDE_RAD)));
    }

    @Test
    void whenLatitudeAboveItsMax_ShouldThrowLatitudeException() {
        assertThrows(EntityException.class, () -> new Latitude(Math.nextUp(Latitude.MAX_LATITUDE_RAD)));
    }

    @Test
    void whenLatitudeIsWithinRange_ShouldKeepIt() {
        assertKept(Latitude.MIN_LATITUDE_RAD);
        assertKept(0.73117);
        assertKept(Latitude.MAX_LATITUDE_RAD);
    }

    @Test
    void whenLatitudeIsNaN_ShouldThrowLatitudeException() {
        assertThrows(EntityException.class, () -> new Latitude(Double.NaN));
    }

    private static void assertKept(double latitude) {
        assertEquals(latitude, new Latitude(latitude).getT(), 0.0);
    }
}
