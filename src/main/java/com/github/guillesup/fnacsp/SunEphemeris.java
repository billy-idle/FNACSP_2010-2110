package com.github.guillesup.fnacsp;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Stream;

/**
 * An immutable series of sun positions at one site over a time interval, at a fixed step. The interval includes its
 * start and excludes its end. Positions are computed in parallel.
 */
public final class SunEphemeris {

    private final Site observerSite;
    private final List<SunPosition> sunPositions;

    private SunEphemeris(Site observerSite, List<SunPosition> sunPositions) {
        this.observerSite = observerSite;
        this.sunPositions = sunPositions;
    }

    /**
     * Today's ephemeris in the given time zone, minute by minute, using {@link Algorithm#FIVE}.
     *
     * @param zoneId time zone ID; "today" is taken from the system clock in this zone
     * @param site   where the sun is observed from
     * @return today's ephemeris
     * @throws IllegalArgumentException if an instant of the day is out of range
     */
    public static SunEphemeris today(ZoneId zoneId, Site site) {
        return forDay(LocalDate.now(zoneId), zoneId, site);
    }

    /**
     * The ephemeris of one day in the given time zone, minute by minute, using {@link Algorithm#FIVE}. The day runs
     * from its start to the start of the next day, so it can be 23 or 25 hours long where the clocks change.
     *
     * @param date   calendar date in {@code zoneId}
     * @param zoneId time zone ID
     * @param site   where the sun is observed from
     * @return the day's ephemeris
     * @throws IllegalArgumentException if an instant of the day is out of range
     */
    public static SunEphemeris forDay(LocalDate date, ZoneId zoneId, Site site) {
        return compute(Algorithm.FIVE, ChronoUnit.MINUTES, date.atStartOfDay(zoneId),
                date.plusDays(1).atStartOfDay(zoneId), site);
    }

    /**
     * Computes an ephemeris from {@code start} up to, but not including, {@code end}, one position per {@code step}.
     * An interval shorter than one step produces a single position at {@code start}.
     *
     * @param algorithm algorithm to evaluate
     * @param step      step between positions, added with
     *                  {@link ZonedDateTime#plus(long, java.time.temporal.TemporalUnit)}
     * @param start     first instant; every instant must be in [{@link Algorithm#BEGINNING_TIME_INTERVAL},
     *                  {@link Algorithm#END_TIME_INTERVAL}] UTC
     * @param end       end of the interval, excluded
     * @param site      where the sun is observed from
     * @return the computed ephemeris
     * @throws IllegalArgumentException if {@code start} is not before {@code end}, or an instant is out of range
     */
    public static SunEphemeris compute(Algorithm algorithm, ChronoUnit step, ZonedDateTime start, ZonedDateTime end,
                                       Site site) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start " + start + " must be before end " + end);
        }
        // validate and compute the first instant before building the remaining list
        SunPosition first = algorithm.compute(start, site);
        List<ZonedDateTime> remaining = Stream.iterate(start.plus(1, step), instant -> instant.isBefore(end),
                instant -> instant.plus(1, step)).toList();
        List<SunPosition> positions = Stream.concat(Stream.of(first),
                remaining.parallelStream().map(instant -> algorithm.compute(instant, site))).toList();
        return new SunEphemeris(site, positions);
    }

    /**
     * Returns the site for this series.
     *
     * @return the site
     */
    public Site site() {
        return observerSite;
    }

    /**
     * Returns the computed positions in chronological order.
     *
     * @return an unmodifiable list of positions
     */
    public List<SunPosition> positions() {
        return sunPositions;
    }

    /**
     * Formats a table with one row per position, headed by the zone and date of the first one. Numbers and month names
     * follow the default locale.
     *
     * @return the table, with a legend of the units
     */
    @Override
    public String toString() {
        return SunPosition.formatTable(sunPositions);
    }
}
