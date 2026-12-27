package com.github.guillesup.fnacsp;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Formatter;
import java.util.List;

/**
 * The position of the sun at one instant and site. Angles are in radians.
 *
 * @param zonedDateTime  the instant, in the zone it was given in
 * @param site           where the sun is observed from
 * @param rightAscension [0, 2PI] rad
 * @param declination    [-PI/2, PI/2] rad
 * @param hourAngle      radians; not normalized to [-PI, PI] and can be as low as -3PI
 * @param zenith         corrected for atmospheric refraction, [0, PI] rad
 * @param azimuth        [-PI, PI] rad, measured from the south and positive towards the west
 */
public record SunPosition(ZonedDateTime zonedDateTime, Site site, double rightAscension, double declination,
                          double hourAngle, double zenith, double azimuth) {

    /**
     * Computes the sun position at the current instant in the given zone, using {@link Algorithm#FIVE}.
     *
     * @param zoneId time zone ID in which the instant is expressed
     * @param site   where the sun is observed from
     * @return the current sun position
     * @throws IllegalArgumentException if the current instant is out of range
     */
    public static SunPosition now(ZoneId zoneId, Site site) {
        return Algorithm.FIVE.compute(ZonedDateTime.now(zoneId), site);
    }

    /**
     * Returns whether the parallax-corrected sun is above the horizon. Refraction cannot change the answer, as it is
     * only applied above it.
     *
     * @return {@code true} if the sun is above the horizon
     */
    public boolean isDaytime() {
        return zenith < Algorithm.PIM;
    }

    /**
     * Returns a human-readable time-of-day label.
     *
     * @return {@code "Daytime"} if {@link #isDaytime()}, otherwise {@code "Night"}
     */
    public String timeOfDay() {
        return isDaytime() ? "Daytime" : "Night";
    }

    /**
     * Formats this position as a table of one row, headed by its zone and date. Numbers and month names follow the
     * default locale.
     *
     * @return the table, with a legend of the units
     */
    @Override
    public String toString() {
        return formatTable(List.of(this));
    }

    /**
     * Formats positions as a table with one row each, in list order. The heading takes its zone, date, longitude and
     * latitude from the first position, so the list is expected to share them. Numbers and month names follow the
     * default locale.
     *
     * @param positions the positions to format, at least one
     * @return the table, with a legend of the units
     * @throws java.util.NoSuchElementException if {@code positions} is empty
     */
    static String formatTable(List<SunPosition> positions) {
        SunPosition first = positions.getFirst();
        ZonedDateTime firstInstant = first.zonedDateTime();
        Site site = first.site();

        // 101 characters plus line separator per row, plus the heading and legend
        StringBuilder table = new StringBuilder(
                positions.size() * (101 + System.lineSeparator().length()) + 400);

        // writes straight into the table, without temporary Strings for the heading, rows or legend
        try (Formatter formatter = new Formatter(table)) {
            formatter.format("Sun Ephemeris for %1$s at Long. %3$f and Lat. %4$f on %2$tB %2$te of %2$tY%n%n",
                    firstInstant.getZone(), firstInstant, site.longitude(), site.latitude());
            formatter.format("%-10s %-10s %-10s %-13s %-15s %-10s %8s %8s %8s%n",
                    "Time", "Zenith", "Azimuth", "Right Asc.", "Declination", "Hour Angle", "Pres.", "Temp.",
                    "ToD");

            for (SunPosition position : positions) {
                Site positionSite = position.site();
                formatter.format("%tT%9.3f%12.3f%12.3f%15.3f%15.3f%10.1f%10.1f%10s%n",
                        position.zonedDateTime(), position.zenith(), position.azimuth(), position.rightAscension(),
                        position.declination(), position.hourAngle(), positionSite.pressure(),
                        positionSite.temperature(), position.timeOfDay());
            }

            formatter.format("%n%s%n%s%n%s%n%s%n",
                    "* angles in radians (rad)",
                    "* Pressure in atmospheres (atm)",
                    "* Temperature in Celsius degrees (°C)",
                    "* ToD stands for \"Time of Day\"");
        }

        return table.toString();
    }
}
