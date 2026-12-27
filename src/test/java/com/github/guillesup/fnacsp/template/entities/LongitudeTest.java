package com.github.guillesup.fnacsp.template.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LongitudeTest {

    @Test
    void whenLongitudeBelowItsMin_ShouldThrowLongitudeException() {
        assertThrows(EntityException.class, () -> new Longitude(Math.nextDown(Longitude.MIN_LONGITUDE_RAD)));
    }

    @Test
    void whenLongitudeAboveItsMax_ShouldThrowLongitudeException() {
        assertThrows(EntityException.class, () -> new Longitude(Math.nextUp(Longitude.MAX_LONGITUDE_RAD)));
    }

    @Test
    void whenLongitudeIsWithinRange_ShouldKeepIt() {
        assertKept(Longitude.MIN_LONGITUDE_RAD);
        assertKept(0.21787);
        assertKept(Longitude.MAX_LONGITUDE_RAD);
    }

    @Test
    void whenLongitudeIsNaN_ShouldThrowLongitudeException() {
        assertThrows(EntityException.class, () -> new Longitude(Double.NaN));
    }

    private static void assertKept(double longitude) {
        assertEquals(longitude, new Longitude(longitude).getT(), 0.0);
    }
}
