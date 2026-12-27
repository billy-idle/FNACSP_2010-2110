package com.github.guillesup.fnacsp.template.entities;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeTest {

    @Test
    void whenBeforeBeginningTimeInterval_ShouldThrowTimeException() {
        assertThrows(EntityException.class, () -> new Time(Time.BEGINNING_TIME_INTERVAL.minusNanos(1)));
    }

    @Test
    void whenAfterEndTimeInterval_ShouldThrowTimeException() {
        assertThrows(EntityException.class, () -> new Time(Time.END_TIME_INTERVAL.plusNanos(1)));
    }

    @Test
    void whenAtEitherLimit_ShouldAcceptTime() {
        assertEquals(Time.BEGINNING_TIME_INTERVAL, new Time(Time.BEGINNING_TIME_INTERVAL).getT());
        assertEquals(Time.END_TIME_INTERVAL, new Time(Time.END_TIME_INTERVAL).getT());
    }

    @Test
    void whenInRangeAtUtcButNotLocally_ShouldAcceptTime() {
        // 31 December 2009 local time, but 2010 in UTC
        ZonedDateTime lower = Time.BEGINNING_TIME_INTERVAL.withZoneSameInstant(ZoneOffset.ofHours(-5));
        assertEquals(lower, new Time(lower).getT());

        // 1 January 2110 05:00 local time, but 00:00 in UTC
        ZonedDateTime upper = Time.END_TIME_INTERVAL.withZoneSameInstant(ZoneOffset.ofHours(5));
        assertEquals(upper, new Time(upper).getT());
    }

    @Test
    void whenBeforeStartAtUtcButInRangeLocally_ShouldThrowTimeException() {
        // 1 January 2010 00:00+05:00 is 31 December 2009 19:00 UTC
        assertThrows(EntityException.class,
                () -> new Time(ZonedDateTime.of(2010, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(5))));
    }

    @Test
    void whenAfterEndAtUtcButInRangeLocally_ShouldThrowTimeException() {
        // 31 December 2109 23:00-05:00 is 1 January 2110 04:00 UTC
        assertThrows(EntityException.class,
                () -> new Time(ZonedDateTime.of(2109, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5))));
    }
}
