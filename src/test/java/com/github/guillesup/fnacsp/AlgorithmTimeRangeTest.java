package com.github.guillesup.fnacsp;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlgorithmTimeRangeTest {

    private static final Site SITE = new Site(0.21787, 0.73117, 1.0, 20.0);

    @Test
    void whenOutsideEitherLimit_ShouldThrow() {
        assertRejected(Algorithm.BEGINNING_TIME_INTERVAL.minusNanos(1));
        assertRejected(Algorithm.END_TIME_INTERVAL.plusNanos(1));
    }

    @Test
    void whenAtEitherLimitInAnyZone_ShouldAccept() {
        // 31 December 2009 local time, but 2010 in UTC
        assertAccepted(Algorithm.BEGINNING_TIME_INTERVAL.withZoneSameInstant(ZoneOffset.ofHours(-5)));
        // 1 January 2110 05:00 local time, but 00:00 in UTC
        assertAccepted(Algorithm.END_TIME_INTERVAL.withZoneSameInstant(ZoneOffset.ofHours(5)));
    }

    @Test
    void whenOutOfRangeAtUtcButInRangeLocally_ShouldThrow() {
        assertRejected(ZonedDateTime.of(2010, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(5)));
        assertRejected(ZonedDateTime.of(2109, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)));
    }

    private static void assertAccepted(ZonedDateTime time) {
        assertDoesNotThrow(() -> Algorithm.FIVE.compute(time, SITE));
    }

    private static void assertRejected(ZonedDateTime time) {
        assertThrows(IllegalArgumentException.class, () -> Algorithm.FIVE.compute(time, SITE));
    }
}
