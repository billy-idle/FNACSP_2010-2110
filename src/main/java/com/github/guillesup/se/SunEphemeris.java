package com.github.guillesup.se;

import com.github.guillesup.fnacsp.facade.SunPosition;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Sun positions at one site over a time interval, at a fixed step. The interval includes its start and excludes its
 * end.
 * <p>
 * The positions are created by the constructor and computed by {@link #compute()}. Call it before reading any computed
 * value: the angles and the time of day are meaningless until then.
 * <p>
 * The arrays returned by the getters are new on each call and in chronological order, so the elements at one index
 * belong to the same instant.
 */
class SunEphemeris {
    private final String algorithm;
    private final ChronoUnit timeUnit;
    private final ZonedDateTime end;
    private final double longitude;
    private final double latitude;
    private final double pressure;
    private final double temperature;
    private List<SunPosition> sunPositions;
    private ZonedDateTime start;

    /**
     * Today's ephemeris in the given time zone, minute by minute, using {@code AlgorithmFive}. The day runs from its
     * start to the start of the next one, so it can be 23 or 25 hours long where the clocks change.
     *
     * @param zoneId      time zone ID, such as {@code Europe/Rome}; "today" is taken from the system clock in this zone
     * @param longitude   east of Greenwich, [0, 2PI] rad
     * @param latitude    [-PI/2, PI/2] rad
     * @param pressure    [0.85862324204293, 1.0696274364668] atm
     * @param temperature [-89.2, 55.0] °C
     * @throws java.time.DateTimeException if the zone ID is invalid or unknown
     * @throws RuntimeException            if a site value or an instant of the day is out of range
     */
    public SunEphemeris(String zoneId, double longitude, double latitude, double pressure, double temperature) {
        this(startOfToday(zoneId), longitude, latitude, pressure, temperature);
    }

    /**
     * The ephemeris of one day, minute by minute, using {@code AlgorithmFive}. Package-private so that tests can choose
     * the day.
     *
     * @param startOfDay  first instant of the day; its zone determines where the day ends
     * @param longitude   east of Greenwich, [0, 2PI] rad
     * @param latitude    [-PI/2, PI/2] rad
     * @param pressure    [0.85862324204293, 1.0696274364668] atm
     * @param temperature [-89.2, 55.0] °C
     */
    SunEphemeris(ZonedDateTime startOfDay, double longitude, double latitude, double pressure,
                         double temperature) {
        this("AlgorithmFive",
                ChronoUnit.MINUTES,
                startOfDay,
                startOfDay.toLocalDate().plusDays(1).atStartOfDay(startOfDay.getZone()),
                longitude,
                latitude,
                pressure,
                temperature);
    }

    /**
     * Returns the start of the current day in the given time zone.
     *
     * @param zoneId time zone ID
     * @return the first instant of the current day in that zone, which is not midnight if the clocks skip it
     */
    private static ZonedDateTime startOfToday(String zoneId) {
        ZoneId zone = ZoneId.of(zoneId);
        return LocalDate.now(zone).atStartOfDay(zone);
    }

    /**
     * Ephemeris from {@code start} up to, but not including, {@code end}, one position per {@code timeUnit}. An
     * interval shorter than one step gives a single position, at {@code start}.
     *
     * @param algorithm   simple class name of the algorithm, {@code AlgorithmOne} to {@code AlgorithmFive}
     * @param timeUnit    step between positions, added with
     *                    {@link ZonedDateTime#plus(long, java.time.temporal.TemporalUnit)}
     * @param start       first instant; every instant must be from 2010-01-01T00:00 to 2110-01-01T00:00 UTC
     * @param end         end of the interval, excluded
     * @param longitude   east of Greenwich, [0, 2PI] rad
     * @param latitude    [-PI/2, PI/2] rad
     * @param pressure    [0.85862324204293, 1.0696274364668] atm
     * @param temperature [-89.2, 55.0] °C
     * @throws IllegalArgumentException if {@code start} is not before {@code end}
     * @throws RuntimeException         if the algorithm is unknown, or a site value or an instant is out of range
     */
    public SunEphemeris(String algorithm, ChronoUnit timeUnit, ZonedDateTime start, ZonedDateTime end,
                        double longitude, double latitude, double pressure, double temperature) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start " + start + " must be before end " + end);
        }
        this.algorithm = algorithm;
        this.timeUnit = timeUnit;
        this.start = start;
        this.end = end;
        this.longitude = longitude;
        this.latitude = latitude;
        this.pressure = pressure;
        this.temperature = temperature;
        setUpList();
    }

    // Creates the positions, advancing start up to end; the site values are validated once for all of them
    private void setUpList() {
        this.sunPositions = new ArrayList<>((int) this.timeUnit.between(start, end));

        Function<ZonedDateTime, SunPosition> positionAt = SunPosition.forSite(
                this.algorithm,
                this.longitude,
                this.latitude,
                this.pressure,
                this.temperature);

        do {
            this.sunPositions.add(positionAt.apply(this.start));

            this.start = this.start.plus(1, this.timeUnit);

        } while (this.start.isBefore(this.end));
    }

    /**
     * Computes every position, in parallel.
     */
    public void compute() {
        sunPositions.parallelStream().forEach(SunPosition::compute);
    }

    /**
     * Returns the zenith angles for the series.
     *
     * @return zenith angle of each position, corrected for refraction, in radians
     */
    public double[] getZenith() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getZenith).toArray();
    }

    /**
     * Returns the azimuth angles for the series.
     *
     * @return azimuth of each position, [-PI, PI] rad, measured from the south and positive towards the west
     */
    public double[] getAzimuth() {
        return sunPositions.stream().mapToDouble(SunPosition::getAzimuth).toArray();
    }

    /**
     * Returns the right ascensions for the series.
     *
     * @return right ascension of each position, [0, 2PI] rad
     */
    public double[] getRightAscension() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getRightAscension).toArray();
    }

    /**
     * Returns the declinations for the series.
     *
     * @return declination of each position, [-PI/2, PI/2] rad
     */
    public double[] getDeclination() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getDeclination).toArray();
    }

    /**
     * Returns the hour angles for the series.
     *
     * @return hour angle of each position, in radians; it is not normalized to [-PI, PI] and can be as low
     * as -3PI
     */
    public double[] getHourAngle() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getHourAngle).toArray();
    }

    /**
     * Returns the instants for the series.
     *
     * @return instant of each position; available without calling {@link #compute()}
     */
    public ZonedDateTime[] getTimeInterval() {
        return this.sunPositions.stream().map(SunPosition::getZonedDateTime).toArray(ZonedDateTime[]::new);
    }

    /**
     * Returns the time-of-day labels for the series.
     *
     * @return {@code "Daytime"} where the parallax-corrected (unrefracted) sun is above the horizon, otherwise
     * {@code "Night"}
     */
    public String[] getTimeOfDay() {
        return this.sunPositions.stream().map(SunPosition::getTimeOfDay).toArray(String[]::new);
    }

    /**
     * Returns the site longitude.
     *
     * @return longitude of the site, in radians
     */
    public double getLongitude() {
        return sunPositions.getFirst().getLongitude();
    }

    /**
     * Returns the site latitude.
     *
     * @return latitude of the site, in radians
     */
    public double getLatitude() {
        return sunPositions.getFirst().getLatitude();
    }

    /**
     * Returns the pressures for the series.
     *
     * @return pressure in atmospheres, repeated for each position
     */
    public double[] getPressure() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getPressure).toArray();
    }

    /**
     * Returns the temperatures for the series.
     *
     * @return temperature in °C, repeated for each position
     */
    public double[] getTemperature() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getTemperature).toArray();
    }

    /**
     * Formats a table with one row per position, headed by the zone and date of the first one. Rows show the time
     * without the date, and numbers follow the default locale. Call {@link #compute()} first.
     *
     * @return the table, with a legend of the units
     */
    @Override
    public String toString() {
        StringBuilder table = new StringBuilder();
        StringBuilder row = new StringBuilder();

        ZonedDateTime firstInstant = sunPositions.getFirst().getZonedDateTime();

        String desc = String.format("Sun Ephemeris for %1$s at Long. %3$f and Lat. %4$f on %2$tB %2$te of %2$tY%n%n",
                firstInstant.getZone(), firstInstant, getLongitude(),
                getLatitude());

        String tableHeader = String.format("%-10s %-10s %-10s %-13s %-15s %-10s %8s %8s %8s%n", "Time", "Zenith",
                "Azimuth", "Right Asc.", "Declination", "Hour Angle", "Pres.", "Temp.", "ToD");

        for (SunPosition position : sunPositions) {
            row.append(String.format("%tT", position.getZonedDateTime()))
                    .append(String.format("%9.3f", position.getZenith()))
                    .append(String.format("%12.3f", position.getAzimuth()))
                    .append(String.format("%12.3f", position.getRightAscension()))
                    .append(String.format("%15.3f", position.getDeclination()))
                    .append(String.format("%15.3f", position.getHourAngle()))
                    .append(String.format("%10.1f", position.getPressure()))
                    .append(String.format("%10.1f", position.getTemperature()))
                    .append(String.format("%10s%n", position.getTimeOfDay()));
        }

        String footer = String.format("%n%s%n%s%n%s%n%s%n", "* angles in radians (rad)",
                "* Pressure in atmospheres (atm)", "* Temperature in Celsius degrees (°C)",
                "* ToD stands for \"Time of Day\"");

        table.append(desc).append(tableHeader).append(row).append(footer);

        return table.toString();
    }
}
