package com.github.guillesup.fnacsp.facade;


import com.github.guillesup.fnacsp.template.algorithms.Algorithm;
import com.github.guillesup.fnacsp.template.algorithms.factory.AlgorithmFactory;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.function.Function;

/**
 * The position of the sun at one site and instant. This is the entry point to the algorithms (Facade design pattern).
 * <p>
 * A position is created with its inputs, which are validated at once, then computed by {@link #compute()}. Call it
 * before reading the angles or the time of day, which are meaningless until then. Angles are in radians.
 */
public final class SunPosition {

    private final Algorithm algorithm;

    /**
     * The position at the current instant, using {@code AlgorithmFive}, the most precise one. The instant is read from
     * the system clock when the object is created.
     *
     * @param zoneId      time zone ID, such as {@code Europe/Rome}, in which the instant is expressed
     * @param longitude   east of Greenwich, [0, 2PI] rad; western longitudes are 2PI minus their size
     * @param latitude    [-PI/2, PI/2] rad, positive to the north
     * @param pressure    [0.85862324204293, 1.0696274364668] atm
     * @param temperature [-89.2, 55.0] °C
     * @throws java.time.DateTimeException if the zone ID is invalid or unknown
     * @throws RuntimeException            if a site value or the current instant is out of range
     */
    public SunPosition(String zoneId, double longitude, double latitude, double pressure, double temperature) {
        this("AlgorithmFive", ZonedDateTime.now().withZoneSameInstant(ZoneId.of(zoneId)), longitude,
                latitude, pressure, temperature);
    }

    /**
     * The position at a given instant.
     *
     * @param algorithmClassName simple class name, {@code AlgorithmOne} to {@code AlgorithmFive}
     * @param zonedDateTime      from 2010-01-01T00:00 to 2110-01-01T00:00 UTC, in any zone
     * @param longitude          east of Greenwich, [0, 2PI] rad; western longitudes are 2PI minus their size
     * @param latitude           [-PI/2, PI/2] rad, positive to the north
     * @param pressure           [0.85862324204293, 1.0696274364668] atm
     * @param temperature        [-89.2, 55.0] °C
     * @throws RuntimeException if the algorithm is unknown or an input is out of range
     */
    public SunPosition(String algorithmClassName, ZonedDateTime zonedDateTime, double longitude,
                       double latitude, double pressure, double temperature) {
        this.algorithm = AlgorithmFactory.createInstance(algorithmClassName, zonedDateTime, longitude, latitude,
                pressure, temperature);
    }

    /**
     * Wraps an algorithm whose inputs are already validated.
     */
    private SunPosition(Algorithm algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * For many instants at one site: the site values are validated once, by this call, and shared by every position.
     * For example:
     * <pre>{@code
     * Function<ZonedDateTime, SunPosition> rome =
     *         SunPosition.forSite("AlgorithmFive", 0.21787, 0.73117, 1.0, 20.0);
     * SunPosition position = rome.apply(ZonedDateTime.now());
     * position.compute();
     * }</pre>
     *
     * @param algorithmClassName simple class name, {@code AlgorithmOne} to {@code AlgorithmFive}
     * @param longitude          east of Greenwich, [0, 2PI] rad; western longitudes are 2PI minus their size
     * @param latitude           [-PI/2, PI/2] rad, positive to the north
     * @param pressure           [0.85862324204293, 1.0696274364668] atm
     * @param temperature        [-89.2, 55.0] °C
     * @return a function creating the position, not yet computed, for an instant from 2010 to 2110 UTC; it throws a
     * {@link RuntimeException} for an instant out of range
     * @throws RuntimeException if the algorithm is unknown or a site value is out of range
     */
    public static Function<ZonedDateTime, SunPosition> forSite(String algorithmClassName, double longitude,
                                                               double latitude, double pressure, double temperature) {
        return AlgorithmFactory.forSite(algorithmClassName, longitude, latitude, pressure, temperature)
                .andThen(SunPosition::new);
    }

    /**
     * Computes the right ascension, declination, hour angle, zenith, azimuth and time of day.
     */
    public void compute() {
        algorithm.compute();
    }

    /**
     * Returns the zenith angle.
     *
     * @return zenith angle, corrected for atmospheric refraction, [0, PI] rad
     */
    public double getZenith() {
        return algorithm.getZenith();
    }

    /**
     * Returns the azimuth angle.
     *
     * @return azimuth, [-PI, PI] rad, measured from the south and positive towards the west
     */
    public double getAzimuth() {
        return algorithm.getAzimuth();
    }

    /**
     * Returns the right ascension.
     *
     * @return right ascension, [0, 2PI] rad
     */
    public double getRightAscension() {
        return algorithm.getRightAscension();
    }

    /**
     * Returns the declination.
     *
     * @return declination, [-PI/2, PI/2] rad
     */
    public double getDeclination() {
        return algorithm.getDeclination();
    }

    /**
     * Returns the hour angle.
     *
     * @return hour angle in radians; it is not normalized to [-PI, PI] and can be as low as -3PI
     */
    public double getHourAngle() {
        return algorithm.getHourAngle();
    }

    /**
     * Returns whether the sun is above the horizon.
     *
     * @return {@code "Daytime"} if the parallax-corrected (unrefracted) sun is above the horizon, otherwise
     * {@code "Night"}
     */
    public String getTimeOfDay() {
        return algorithm.getTimeOfDay();
    }

    /**
     * Returns the instant.
     *
     * @return the instant, in the zone it was given in
     */
    public ZonedDateTime getZonedDateTime() {
        return algorithm.getZonedDateTime();
    }

    /**
     * Returns the site longitude.
     *
     * @return longitude of the site, in radians
     */
    public double getLongitude() {
        return algorithm.getLongitude();
    }

    /**
     * Returns the site latitude.
     *
     * @return latitude of the site, in radians
     */
    public double getLatitude() {
        return algorithm.getLatitude();
    }

    /**
     * Returns the site pressure.
     *
     * @return pressure at the site, in atmospheres
     */
    public double getPressure() {
        return algorithm.getPressure();
    }

    /**
     * Returns the site temperature.
     *
     * @return temperature at the site, in °C
     */
    public double getTemperature() {
        return algorithm.getTemperature();
    }

    /**
     * Formats the position as a table of one row, headed by the zone and date. Numbers follow the default locale.
     * Call {@link #compute()} first.
     *
     * @return the table, with a legend of the units
     */
    @Override
    public String toString() {
        StringBuilder table = new StringBuilder();
        StringBuilder row = new StringBuilder();

        String desc = String.format("Sun Ephemeris for %1$s at Long. %3$f and Lat. %4$f on %2$tB %2$te of %2$tY%n%n",
                getZonedDateTime().getZone(), getZonedDateTime(), getLongitude(), getLatitude());

        String tableHeader = String.format("%-10s %-10s %-10s %-13s %-15s %-10s %8s %8s %8s%n", "Time", "Zenith",
                "Azimuth", "Right Asc.", "Declination", "Hour Angle", "Pres.", "Temp.", "ToD");

        row.append(String.format("%tT", getZonedDateTime()))
                .append(String.format("%9.3f", getZenith()))
                .append(String.format("%12.3f", getAzimuth()))
                .append(String.format("%12.3f", getRightAscension()))
                .append(String.format("%15.3f", getDeclination()))
                .append(String.format("%15.3f", getHourAngle()))
                .append(String.format("%10.1f", getPressure()))
                .append(String.format("%10.1f", getTemperature()))
                .append(String.format("%10s%n", getTimeOfDay()));

        String footer = String.format("%n%s%n%s%n%s%n%s%n", "* angles in radians (rad)",
                "* Pressure in atmospheres (atm)", "* Temperature in Celsius degrees (°C)",
                "* ToD stands for \"Time of Day\"");

        table.append(desc).append(tableHeader).append(row).append(footer);

        return table.toString();
    }
}
