package com.github.guillesup.fnacsp;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Roberto Grena's "Five New Algorithms for the Computation of Sun Position from 2010 to 2110", ordered from simplest
 * ({@link #ONE}) to most precise ({@link #FIVE}). {@link #compute(ZonedDateTime, Site)} derives the time scales,
 * evaluates the algorithm's equatorial series, and applies the shared local-coordinate conversion, parallax and
 * refraction corrections. All angles are in radians and all constants match the C++ original.
 */
public enum Algorithm {

    /**
     * Simplest algorithm: computes right ascension and declination directly from two annual harmonics, without
     * going through ecliptic coordinates.
     */
    ONE {
        @Override
        Equatorial equatorial(double t, double te, double longitude) {
            double wte = 0.017202786 * te;
            double s1 = Math.sin(wte);
            double c1 = Math.cos(wte);
            double s2 = 2.0 * s1 * c1;
            double c2 = (c1 + s1) * (c1 - s1);

            double rightAscension = -1.38880 + 1.72027920e-2 * te + 3.199e-2 * s1 - 2.65e-3 * c1
                    + 4.050e-2 * s2 + 1.525e-2 * c2;
            double declination = 6.57e-3 + 7.347e-2 * s1 - 3.9919e-1 * c1 + 7.3e-4 * s2 - 6.60e-3 * c2;
            double hourAngle = 1.75283 + 6.3003881 * t + longitude - rightAscension;

            // Reduced to [0, 2PI] only after the hour angle. The C++ original computes the hour angle from
            // fmod(rightAscension, PI2), which matches this once toPosition shifts it. Reducing to [0, 2PI]
            // earlier would change the hour angle by 2PI for some dates near 2060.
            return new Equatorial(toConventionalRange(rightAscension), declination, hourAngle);
        }
    },

    /**
     * Computes right ascension and declination directly from four annual harmonics, without going through ecliptic
     * coordinates.
     */
    TWO {
        @Override
        Equatorial equatorial(double t, double te, double longitude) {
            double wte = 0.017202786 * te;
            double s1 = Math.sin(wte);
            double c1 = Math.cos(wte);
            double s2 = 2.0 * s1 * c1;
            double c2 = (c1 + s1) * (c1 - s1);
            double s3 = s2 * c1 + c2 * s1;
            double c3 = c2 * c1 - s2 * s1;
            double s4 = 2.0 * s2 * c2;
            double c4 = (c2 + s2) * (c2 - s2);

            double rightAscension = -1.38880 + 1.72027920e-2 * te + 3.199e-2 * s1 - 2.65e-3 * c1
                    + 4.050e-2 * s2 + 1.525e-2 * c2 + 1.33e-3 * s3 + 3.8e-4 * c3 + 7.3e-4 * s4 + 6.2e-4 * c4;
            double declination = 6.57e-3 + 7.347e-2 * s1 - 3.9919e-1 * c1 + 7.3e-4 * s2 - 6.60e-3 * c2
                    + 1.50e-3 * s3 - 2.58e-3 * c3 + 6e-5 * s4 - 1.3e-4 * c4;
            double hourAngle = 1.75283 + 6.3003881 * t + longitude - rightAscension;

            // Reduced to [0, 2PI] only after the hour angle. The C++ original computes the hour angle from
            // fmod(rightAscension, PI2), which matches this once toPosition shifts it. Reducing to [0, 2PI]
            // earlier would change the hour angle by 2PI for some dates near 2060.
            return new Equatorial(toConventionalRange(rightAscension), declination, hourAngle);
        }
    },

    /**
     * Takes the ecliptic longitude from two annual harmonics without correcting for nutation, then converts to
     * equatorial coordinates.
     */
    THREE {
        @Override
        Equatorial equatorial(double t, double te, double longitude) {
            double wte = 0.0172019715 * te;
            double lambda = -1.388803 + 1.720279216e-2 * te + 3.3366e-2 * Math.sin(wte - 0.06172)
                    + 3.53e-4 * Math.sin(2.0 * wte - 0.1163);
            double epsilon = 4.089567e-1 - 6.19e-9 * te;
            double sl = Math.sin(lambda);
            double cl = Math.cos(lambda);
            double se = Math.sin(epsilon);
            double ce = Math.sqrt(1 - se * se);

            double rightAscension = toConventionalRange(Math.atan2(sl * ce, cl));
            double declination = Math.asin(sl * se);
            double hourAngle = 1.7528311 + 6.300388099 * t + longitude - rightAscension;

            return new Equatorial(rightAscension, declination, hourAngle);
        }
    },

    /**
     * Takes the ecliptic longitude from two annual harmonics without the long-period terms of {@link #FIVE}, and
     * corrects for nutation.
     */
    FOUR {
        @Override
        Equatorial equatorial(double t, double te, double longitude) {
            double wte = 0.0172019715 * te;
            double l = 1.752790 + 1.720279216e-2 * te + 3.3366e-2 * Math.sin(wte - 0.06172)
                    + 3.53e-4 * Math.sin(2.0 * wte - 0.1163);
            double nu = 9.282e-4 * te - 0.8;
            double deltaLambda = 8.34e-5 * Math.sin(nu);
            double lambda = l + PI + deltaLambda;
            double epsilon = 4.089567e-1 - 6.19e-9 * te + 4.46e-5 * Math.cos(nu);
            double sl = Math.sin(lambda);
            double cl = Math.cos(lambda);
            double se = Math.sin(epsilon);
            double ce = Math.sqrt(1 - se * se);

            double rightAscension = toConventionalRange(Math.atan2(sl * ce, cl));
            double declination = Math.asin(sl * se);
            double hourAngle = 1.7528311 + 6.300388099 * t + longitude - rightAscension + 0.92 * deltaLambda;

            return new Equatorial(rightAscension, declination, hourAngle);
        }
    },

    /**
     * Most precise algorithm: adds long-period terms to the annual harmonics of the ecliptic longitude and corrects
     * for nutation.
     */
    FIVE {
        @Override
        Equatorial equatorial(double t, double te, double longitude) {
            double wte = 0.0172019715 * te;
            double s1 = Math.sin(wte);
            double c1 = Math.cos(wte);
            double s2 = 2.0 * s1 * c1;
            double c2 = (c1 + s1) * (c1 - s1);
            double s3 = s2 * c1 + c2 * s1;
            double c3 = c2 * c1 - s2 * s1;

            double l = 1.7527901
                    + 1.7202792159e-2 * te
                    + 3.33024e-2 * s1 - 2.0582e-3 * c1
                    + 3.512e-4 * s2 - 4.07e-5 * c2
                    + 5.2e-6 * s3 - 9e-7 * c3
                    - 8.23e-5 * s1 * Math.sin(2.92e-5 * te)
                    + 1.27e-5 * Math.sin(1.49e-3 * te - 2.337)
                    + 1.21e-5 * Math.sin(4.31e-3 * te + 3.065)
                    + 2.33e-5 * Math.sin(1.076e-2 * te - 1.533)
                    + 3.49e-5 * Math.sin(1.575e-2 * te - 2.358)
                    + 2.67e-5 * Math.sin(2.152e-2 * te + 0.074)
                    + 1.28e-5 * Math.sin(3.152e-2 * te + 1.547)
                    + 3.14e-5 * Math.sin(2.1277e-1 * te - 0.488);

            double nu = 9.282e-4 * te - 0.8;
            double deltaLambda = 8.34e-5 * Math.sin(nu);
            double lambda = l + PI + deltaLambda;
            double epsilon = 4.089567e-1 - 6.19e-9 * te + 4.46e-5 * Math.cos(nu);
            double sl = Math.sin(lambda);
            double cl = Math.cos(lambda);
            double se = Math.sin(epsilon);
            double ce = Math.sqrt(1 - se * se);

            double rightAscension = toConventionalRange(Math.atan2(sl * ce, cl));
            double declination = Math.asin(sl * se);
            double hourAngle = 1.7528311 + 6.300388099 * t + longitude - rightAscension + 0.92 * deltaLambda;

            return new Equatorial(rightAscension, declination, hourAngle);
        }
    };

    /**
     * Earliest accepted instant.
     */
    public static final ZonedDateTime BEGINNING_TIME_INTERVAL =
            ZonedDateTime.of(2010, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    /**
     * Latest accepted instant.
     */
    public static final ZonedDateTime END_TIME_INTERVAL =
            ZonedDateTime.of(2110, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    // Truncated as in the C++ original
    static final double PI = 3.14159265358979;
    static final double PIM = 1.57079632679490;
    static final double PI2 = 6.28318530717959;

    private static final ZonedDateTime MIDPOINT = ZonedDateTime.of(2060, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    /**
     * Computes the position of the sun at the given instant and site.
     *
     * @param zonedDateTime from 2010-01-01T00:00 to 2110-01-01T00:00 UTC, both included, in any zone
     * @param site          where it is observed from
     * @return the computed sun position
     * @throws IllegalArgumentException if the instant is out of range
     */
    public SunPosition compute(ZonedDateTime zonedDateTime, Site site) {
        if (zonedDateTime.isBefore(BEGINNING_TIME_INTERVAL) || zonedDateTime.isAfter(END_TIME_INTERVAL)) {
            throw new IllegalArgumentException("ZonedDateTime must be between " + BEGINNING_TIME_INTERVAL + " and "
                    + END_TIME_INTERVAL + ", but was " + zonedDateTime);
        }
        ZonedDateTime utc = zonedDateTime.withZoneSameInstant(ZoneOffset.UTC);
        // Days from 2060-01-01T00:00 UTC: t in Universal Time, te in Terrestrial Time. The difference between the two
        // time scales, in seconds, is estimated from the year.
        double dt = 96.4 + 0.567 * (utc.getYear() - 2061);
        double t = ChronoUnit.NANOS.between(MIDPOINT, utc) / 8.64e13;
        double te = t + 1.1574e-5 * dt;

        return toPosition(zonedDateTime, site, equatorial(t, te, site.longitude()));
    }

    /**
     * Evaluates this algorithm's series for the sun's equatorial coordinates. This is the only step that differs
     * between algorithms.
     *
     * @param t         days from 2060-01-01T00:00 UTC, in Universal Time
     * @param te        days from 2060-01-01T00:00 UTC, in Terrestrial Time
     * @param longitude observer's longitude in radians, in [0, 2PI]
     * @return the right ascension, declination and not yet shifted local hour angle
     */
    abstract Equatorial equatorial(double t, double te, double longitude);

    /**
     * Converts equatorial coordinates to local coordinates at the site, the step shared by all algorithms. The hour
     * angle is shifted, then azimuth and the parallax-corrected zenith are computed. The refraction correction is
     * applied to the zenith only when the parallax-corrected elevation is above the horizon.
     *
     * @param zonedDateTime the instant, stored unchanged in the result
     * @param site          where the sun is observed from
     * @param equatorial    the output of an algorithm's {@code equatorial} method, with its hour angle not yet shifted
     * @return the sun position, with angles in radians and the azimuth measured from the south, positive towards the
     *         west
     */
    private static SunPosition toPosition(ZonedDateTime zonedDateTime, Site site, Equatorial equatorial) {
        // Not always in [-PI, PI]: % keeps the sign of the dividend. The reference test values depend on this.
        double hourAngle = ((equatorial.hourAngle() + PI) % PI2) - PI;
        double declination = equatorial.declination();

        double sp = Math.sin(site.latitude());
        double cp = Math.sqrt(1 - sp * sp);
        double sd = Math.sin(declination);
        double cd = Math.sqrt(1 - sd * sd);
        double sH = Math.sin(hourAngle);
        double cH = Math.cos(hourAngle);
        double se0 = sp * sd + cp * cd * cH;

        // ep: elevation with parallax correction, before refraction; de: refraction correction
        double ep = Math.asin(se0) - 4.26e-5 * Math.sqrt(1.0 - se0 * se0);
        double azimuth = Math.atan2(sH, cH * sp - sd * cp / cd);
        double de = 0.0;

        if (ep > 0.0) {
            de = (0.08422 * site.pressure())
                    / ((273.0 + site.temperature()) * Math.tan(ep + 0.003138 / (ep + 0.08919)));
        }

        return new SunPosition(zonedDateTime, site, equatorial.rightAscension(), declination, hourAngle,
                PIM - ep - de, azimuth);
    }

    /**
     * Reduces a right ascension to its conventional range by adding or subtracting whole turns of {@link #PI2}.
     *
     * @param rightAscension in radians, of any sign and magnitude
     * @return the equivalent angle in radians, in [0, 2PI]
     */
    static double toConventionalRange(double rightAscension) {
        double reduced = rightAscension % PI2;
        // + 0.0 normalizes -0.0 (from -0.0 or exact negative multiples of PI2) to +0.0
        return reduced < 0.0 ? reduced + PI2 : reduced + 0.0;
    }

    /**
     * Equatorial coordinates of the sun as computed by one algorithm, before the shared local-coordinate conversion,
     * parallax and refraction corrections.
     *
     * @param rightAscension in radians, in [0, 2PI]
     * @param declination    in radians
     * @param hourAngle      local hour angle in radians, not yet normalized: {@link #compute(ZonedDateTime, Site)}
     *                       shifts it, so implementations of {@code equatorial} must not
     */
    record Equatorial(double rightAscension, double declination, double hourAngle) {
    }
}
