package com.github.guillesup.fnacsp.template.algorithms;


import com.github.guillesup.fnacsp.template.entities.Entity;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Base of the sun position algorithms (Template Method pattern). {@link #compute()} derives the time scales, lets the
 * subclass find the Sun's equatorial coordinates through {@link #setAccuracyLevel()}, and then derives the local
 * coordinates, which are the same for every algorithm. Angles are in radians.
 * <p>
 * The computed values are meaningless until {@link #compute()} has been called. Instances are mutable and not
 * thread-safe, although different instances can be computed in parallel.
 */
public abstract class Algorithm {

    // Truncated as in the C++ original
    static final double PI = 3.14159265358979;
    static final double PIM = 1.57079632679490;
    static final double PI2 = 6.28318530717959;
    final double longitude;
    private final ZonedDateTime zonedDateTime;
    private final double latitude;
    private final double pressure;
    private final double temperature;
    double rightAscension;
    double declination;
    double hourAngle;
    // Days from 2060-01-01T00:00 UTC: t in Universal Time, te in Terrestrial Time
    double t;
    double te;
    private ZonedDateTime zonedDateTimeAtUTC;
    private double zenith;
    private double azimuth;
    // ep: elevation with parallax correction, before refraction; de: refraction correction
    private double ep;
    private double de;

    /**
     * Takes the values of the entities, which have already validated them. They share one type, so the compiler cannot
     * detect swapped arguments.
     *
     * @param time        Time entity, from 2010 to 2110 at UTC
     * @param longitude   Longitude entity, [0, 2PI] rad east of Greenwich
     * @param latitude    Latitude entity, [-PI/2, PI/2] rad
     * @param pressure    Pressure entity, [0.85862324204293, 1.0696274364668] atm
     * @param temperature Temperature entity, [-89.2, 55.0] °C
     */
    Algorithm(Entity time, Entity longitude, Entity latitude, Entity pressure, Entity temperature) {
        this.zonedDateTime = (ZonedDateTime) time.getT();
        this.longitude = (double) longitude.getT();
        this.latitude = (double) latitude.getT();
        this.pressure = (double) pressure.getT();
        this.temperature = (double) temperature.getT();
    }

    /**
     * Computes the right ascension, declination, hour angle, zenith, azimuth and time of day.
     */
    public final void compute() {
        computeTimeScale();
        setAccuracyLevel();
        shiftHourAngleToItsConventionalRange();
        applyFinalComputationallyOptimizedProcedure();
    }

    /**
     * Sets {@code t} and {@code te}. The difference between the two time scales, in seconds, is estimated from the
     * year.
     */
    private void computeTimeScale() {
        zonedDateTimeToUTC();
        double dt = 96.4 + 0.567 * (zonedDateTimeAtUTC.getYear() - 2061);
        t = daysFromTheMidpointOfTheInterval();
        te = t + 1.1574e-5 * dt;
    }

    /**
     * The step that differs between algorithms. Implementations read {@code t}, {@code te} and {@code longitude}, and
     * must set {@code rightAscension} in [0, 2PI], {@code declination} and {@code hourAngle}. The hour angle does not
     * need to be reduced.
     */
    protected abstract void setAccuracyLevel();

    /**
     * Reduces the hour angle. The result is not always in [-PI, PI]: {@code %} keeps the sign of the dividend, so it
     * can be as low as -3PI. The reference test values depend on this.
     */
    private void shiftHourAngleToItsConventionalRange() {
        hourAngle = ((hourAngle + Algorithm.PI) % Algorithm.PI2) - Algorithm.PI;
    }

    /**
     * Derives the zenith and azimuth from the equatorial coordinates, with parallax and refraction corrections.
     */
    private void applyFinalComputationallyOptimizedProcedure() {
        double sp = Math.sin(latitude);
        double cp = Math.sqrt((1 - sp * sp));
        double sd = Math.sin(declination);
        double cd = Math.sqrt(1 - sd * sd);
        double sH = Math.sin(hourAngle);
        double cH = Math.cos(hourAngle);
        double se0 = sp * sd + cp * cd * cH;

        ep = Math.asin(se0) - 4.26e-5 * Math.sqrt(1.0 - se0 * se0);

        azimuth = Math.atan2(sH, cH * sp - sd * cp / cd);

        if (ep > 0.0)
            applyRefractionCorrection();

        zenith = Algorithm.PIM - ep - de;
    }

    /**
     * Sets {@code zonedDateTimeAtUTC} to the same instant in UTC.
     */
    private void zonedDateTimeToUTC() {
        zonedDateTimeAtUTC = zonedDateTime.withZoneSameInstant(ZoneOffset.UTC);
    }

    /**
     * @return days, with their fraction, from 2060-01-01T00:00 UTC to the instant; negative before it
     */
    private double daysFromTheMidpointOfTheInterval() {
        return ChronoUnit.NANOS.between(ZonedDateTime.of(2060, 1,
                1, 0, 0, 0, 0, ZoneOffset.UTC), zonedDateTimeAtUTC) / 8.64e13;
    }

    /**
     * Sets {@code de} from the elevation, pressure and temperature. Only used when the sun is above the horizon.
     */
    private void applyRefractionCorrection() {
        de = (0.08422 * pressure) / ((273.0 + temperature) * Math.tan(ep + 0.003138 / (ep + 0.08919)));
    }

    /**
     * Reduces the right ascension to [0, 2PI], for algorithms whose series can leave that range.
     */
    final void shiftRightAscensionToItsConventionalRange() {
        rightAscension %= Algorithm.PI2;

        if (rightAscension < 0.0)
            rightAscension += Algorithm.PI2;
    }

    /**
     * Returns the azimuth angle.
     *
     * @return azimuth, [-PI, PI] rad, measured from the south and positive towards the west
     */
    public final double getAzimuth() {
        return azimuth;
    }

    /**
     * Returns the right ascension.
     *
     * @return right ascension, [0, 2PI] rad
     */
    public final double getRightAscension() {
        return rightAscension;
    }

    /**
     * Returns the declination.
     *
     * @return declination, [-PI/2, PI/2] rad
     */
    public final double getDeclination() {
        return declination;
    }

    /**
     * Returns the hour angle.
     *
     * @return hour angle in radians; it is not normalized to [-PI, PI] and can be as low as -3PI
     */
    public final double getHourAngle() {
        return hourAngle;
    }

    /**
     * Returns whether the sun is above the horizon.
     *
     * @return {@code "Daytime"} if the parallax-corrected (unrefracted) sun is above the horizon, otherwise
     * {@code "Night"}
     */
    public final String getTimeOfDay() {
        return this.getElevation() > 0.0 ? "Daytime" : "Night";
    }

    /**
     * Returns the elevation angle.
     *
     * @return elevation angle, corrected for refraction, [-PI/2, PI/2] rad
     */
    private double getElevation() {
        return Algorithm.PIM - getZenith();
    }

    /**
     * Returns the zenith angle.
     *
     * @return zenith angle, corrected for atmospheric refraction, [0, PI] rad
     */
    public final double getZenith() {
        return zenith;
    }

    /**
     * Returns the instant.
     *
     * @return the instant, in the zone it was given in
     */
    public final ZonedDateTime getZonedDateTime() {
        return zonedDateTime;
    }

    /**
     * Returns the site longitude.
     *
     * @return longitude of the site, in radians
     */
    public final double getLongitude() {
        return longitude;
    }

    /**
     * Returns the site latitude.
     *
     * @return latitude of the site, in radians
     */
    public final double getLatitude() {
        return latitude;
    }

    /**
     * Returns the site pressure.
     *
     * @return pressure at the site, in atmospheres
     */
    public final double getPressure() {
        return pressure;
    }

    /**
     * Returns the site temperature.
     *
     * @return temperature at the site, in °C
     */
    public final double getTemperature() {
        return temperature;
    }
}