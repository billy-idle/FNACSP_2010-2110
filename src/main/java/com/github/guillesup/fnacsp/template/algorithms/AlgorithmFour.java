package com.github.guillesup.fnacsp.template.algorithms;

import com.github.guillesup.fnacsp.template.entities.Entity;

/**
 * Algorithm 4 of Roberto Grena's "Five New Algorithms for the Computation of Sun Position from 2010 to 2110", the
 * second most detailed of the five. It takes the ecliptic longitude from two annual harmonics, without the long-period
 * terms of {@link AlgorithmFive}, and corrects for nutation.
 */
public final class AlgorithmFour extends Algorithm {

    /**
     * The entities share one type, so the compiler cannot detect swapped arguments.
     *
     * @param time        Time entity, from 2010 to 2110 at UTC
     * @param longitude   Longitude entity, [0, 2PI] rad east of Greenwich
     * @param latitude    Latitude entity, [-PI/2, PI/2] rad
     * @param atmPressure Pressure entity, [0.85862324204293, 1.0696274364668] atm
     * @param temperature Temperature entity, [-89.2, 55.0] °C
     */
    public AlgorithmFour(Entity time, Entity longitude, Entity latitude, Entity atmPressure, Entity temperature) {
        super(time, longitude, latitude, atmPressure, temperature);
    }

    /**
     * Finds the right ascension, declination and unreduced hour angle. The Sun's ecliptic longitude comes from a series
     * in Terrestrial Time and is corrected for nutation; with the obliquity of the ecliptic, it is then converted to
     * equatorial coordinates.
     * <p>
     * The constants are those of the C++ original. Call {@link #compute()} rather than this method, which relies on the
     * time scales that {@code compute()} sets.
     */
    @Override
    public void setAccuracyLevel() {
        double wte = 0.0172019715 * te;
        double l = 1.752790 + 1.720279216e-2 * te + 3.3366e-2 * Math.sin(wte - 0.06172) + 3.53e-4 * Math.sin(2.0 * wte - 0.1163);
        double nu = 9.282e-4 * te - 0.8;
        double deltaLambda = 8.34e-5 * Math.sin(nu);
        double lambda = l + Math.PI + deltaLambda;
        double epsilon = 4.089567e-1 - 6.19e-9 * te + 4.46e-5 * Math.cos(nu);
        double sl = Math.sin(lambda);
        double cl = Math.cos(lambda);
        double se = Math.sin(epsilon);
        double ce = Math.sqrt(1 - se * se);

        rightAscension = Math.atan2(sl * ce, cl);

        if (rightAscension < 0.0)
            rightAscension += PI2;

        declination = Math.asin(sl * se);
        hourAngle = 1.7528311 + 6.300388099 * t + longitude - rightAscension + 0.92 * deltaLambda;

    }
}