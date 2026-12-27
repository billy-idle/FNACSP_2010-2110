package com.github.guillesup.fnacsp.template.entities;

import java.time.ZonedDateTime;

import static java.time.ZoneOffset.UTC;

/**
 * Instant for which the sun position is computed, in any time zone, within the years the algorithms cover.
 */
public final class Time extends Entity<ZonedDateTime> {
    /**
     * Earliest accepted instant.
     */
    public static final ZonedDateTime BEGINNING_TIME_INTERVAL = ZonedDateTime.of(2010, 1,
            1, 0, 0, 0, 0, UTC);
    /**
     * Latest accepted instant.
     */
    public static final ZonedDateTime END_TIME_INTERVAL = ZonedDateTime.of(2110, 1,
            1, 0, 0, 0, 0, UTC);

    /**
     * Creates a validated time entity.
     *
     * @param zonedDateTime from 2010-01-01T00:00 to 2110-01-01T00:00 UTC, both included
     * @throws RuntimeException if the instant is out of range
     */
    public Time(ZonedDateTime zonedDateTime) {
        super(zonedDateTime);
    }

    /**
     * Rejects instants before {@link #BEGINNING_TIME_INTERVAL} or after {@link #END_TIME_INTERVAL}.
     *
     * @throws RuntimeException if the instant is rejected
     */
    @Override
    protected void assesInput() {
        if (this.t.withZoneSameInstant(UTC).isBefore(Time.BEGINNING_TIME_INTERVAL) ||
                this.t.withZoneSameInstant(UTC).isAfter(Time.END_TIME_INTERVAL)) {
            throw new EntityException(
                    "ZoneDateTime must be between " + Time.BEGINNING_TIME_INTERVAL + " and " +
                            Time.END_TIME_INTERVAL);
        }

    }
}