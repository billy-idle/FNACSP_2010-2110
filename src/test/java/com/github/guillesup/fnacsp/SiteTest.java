package com.github.guillesup.fnacsp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SiteTest {

    @Test
    void whenEveryValueIsAtItsLimit_ShouldAccept() {
        assertDoesNotThrow(() -> new Site(Site.MIN_LONGITUDE_RAD, Site.MIN_LATITUDE_RAD, Site.MIN_PRESS_IN_ATM,
                Site.MIN_TEMP_CELSIUS));
        assertDoesNotThrow(() -> new Site(Site.MAX_LONGITUDE_RAD, Site.MAX_LATITUDE_RAD, Site.MAX_PRESS_IN_ATM,
                Site.MAX_TEMP_CELSIUS));
    }

    // one value at a time, immediately outside its range or NaN
    static Stream<Arguments> invalidSites() {
        return Stream.of(
                Arguments.of(Math.nextDown(Site.MIN_LONGITUDE_RAD), 0.0, 1.0, 20.0),
                Arguments.of(Math.nextUp(Site.MAX_LONGITUDE_RAD), 0.0, 1.0, 20.0),
                Arguments.of(Double.NaN, 0.0, 1.0, 20.0),
                Arguments.of(0.0, Math.nextDown(Site.MIN_LATITUDE_RAD), 1.0, 20.0),
                Arguments.of(0.0, Math.nextUp(Site.MAX_LATITUDE_RAD), 1.0, 20.0),
                Arguments.of(0.0, Double.NaN, 1.0, 20.0),
                Arguments.of(0.0, 0.0, Math.nextDown(Site.MIN_PRESS_IN_ATM), 20.0),
                Arguments.of(0.0, 0.0, Math.nextUp(Site.MAX_PRESS_IN_ATM), 20.0),
                Arguments.of(0.0, 0.0, Double.NaN, 20.0),
                Arguments.of(0.0, 0.0, 1.0, Math.nextDown(Site.MIN_TEMP_CELSIUS)),
                Arguments.of(0.0, 0.0, 1.0, Math.nextUp(Site.MAX_TEMP_CELSIUS)),
                Arguments.of(0.0, 0.0, 1.0, Double.NaN)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidSites")
    void whenAValueIsInvalid_ShouldThrow(double longitude, double latitude, double pressure, double temperature) {
        assertThrows(IllegalArgumentException.class, () -> new Site(longitude, latitude, pressure, temperature));
    }
}
