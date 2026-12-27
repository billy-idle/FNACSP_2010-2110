package com.github.guillesup.se;

import com.github.guillesup.fnacsp.facade.SunPosition;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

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
     * @param zoneId
     * @param longitude
     * @param latitude
     * @param pressure
     * @param temperature
     */
    public SunEphemeris(String zoneId, double longitude, double latitude, double pressure, double temperature) {
        this(startOfToday(zoneId), longitude, latitude, pressure, temperature);
    }

    // package-private so that tests can choose the day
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

    private static ZonedDateTime startOfToday(String zoneId) {
        ZoneId zone = ZoneId.of(zoneId);
        return LocalDate.now(zone).atStartOfDay(zone);
    }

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

    private void setUpList() {
        this.sunPositions = new ArrayList<>((int) this.timeUnit.between(start, end));

        do {
            this.sunPositions.add(
                    new SunPosition(
                            this.algorithm,
                            this.start,
                            this.longitude,
                            this.latitude,
                            this.pressure,
                            this.temperature));

            this.start = this.start.plus(1, this.timeUnit);

        } while (this.start.isBefore(this.end));
    }

    public void compute() {
        sunPositions.parallelStream().forEach(SunPosition::compute);
    }

    public double[] getZenith() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getZenith).toArray();
    }

    public double[] getAzimuth() {
        return sunPositions.stream().mapToDouble(SunPosition::getAzimuth).toArray();
    }

    public double[] getRightAscension() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getRightAscension).toArray();
    }

    public double[] getDeclination() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getDeclination).toArray();
    }

    public double[] getHourAngle() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getHourAngle).toArray();
    }

    public ZonedDateTime[] getTimeInterval() {
        return this.sunPositions.stream().map(SunPosition::getZonedDateTime).toArray(ZonedDateTime[]::new);
    }

    public String[] getTimeOfDay() {
        return this.sunPositions.stream().map(SunPosition::getTimeOfDay).toArray(String[]::new);
    }

    public double getLongitude() {
        return sunPositions.getFirst().getLongitude();
    }

    public double getLatitude() {
        return sunPositions.getFirst().getLatitude();
    }

    public double[] getPressure() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getPressure).toArray();
    }

    public double[] getTemperature() {
        return this.sunPositions.stream().mapToDouble(SunPosition::getTemperature).toArray();
    }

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
