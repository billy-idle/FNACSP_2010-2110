package com.github.guillesup.fnacsp.template.algorithms;

import com.github.guillesup.fnacsp.template.entities.Entity;

/**
 * Algorithm 2 of Roberto Grena's "Five New Algorithms for the Computation of Sun Position from 2010 to 2110". It
 * computes the right ascension and declination directly from series of four annual harmonics, without going through
 * ecliptic coordinates. {@link AlgorithmOne} does the same with two.
 */
public final class AlgorithmTwo extends Algorithm {

    /**
     * The entities share one type, so the compiler cannot detect swapped arguments.
     *
     * @param time        Time entity, from 2010 to 2110 at UTC
     * @param longitude   Longitude entity, [0, 2PI] rad east of Greenwich
     * @param latitude    Latitude entity, [-PI/2, PI/2] rad
     * @param atmPressure Pressure entity, [0.85862324204293, 1.0696274364668] atm
     * @param temperature Temperature entity, [-89.2, 55.0] °C
     */
    public AlgorithmTwo(Entity time, Entity longitude, Entity latitude, Entity atmPressure, Entity temperature) {
        super(time, longitude, latitude, atmPressure, temperature);
    }

    /**
     * Finds the right ascension, declination and unreduced hour angle, the first two from series in Terrestrial Time.
     * The right ascension is reduced to [0, 2PI] only after the hour angle is found, as the C++ original computes the
     * hour angle from the unreduced value.
     * <p>
     * The constants are those of the C++ original. Call {@link #compute()} rather than this method, which relies on the
     * time scales that {@code compute()} sets.
     */
    @Override
    public void setAccuracyLevel() {
        double wte = 0.017202786 * te;
        double s1 = Math.sin(wte);
        double c1 = Math.cos(wte);
        double s2 = 2.0 * s1 * c1;
        double c2 = (c1 + s1) * (c1 - s1);
        double s3 = s2 * c1 + c2 * s1;
        double c3 = c2 * c1 - s2 * s1;
        double s4 = 2.0 * s2 * c2;
        double c4 = (c2 + s2) * (c2 - s2);

        rightAscension = -1.38880 + 1.72027920e-2 * te + 3.199e-2 * s1 - 2.65e-3 * c1 + 4.050e-2 * s2 + 1.525e-2 * c2
                + 1.33e-3 * s3 + 3.8e-4 * c3 + 7.3e-4 * s4 + 6.2e-4 * c4;


        declination = 6.57e-3 + 7.347e-2 * s1 - 3.9919e-1 * c1 + 7.3e-4 * s2 - 6.60e-3 * c2 + 1.50e-3 * s3
                - 2.58e-3 * c3 + 6e-5 * s4 - 1.3e-4 * c4;

        hourAngle = 1.75283 + 6.3003881 * t + longitude - rightAscension;

        // after the hour angle, which the C++ original computes from the unshifted value
        shiftRightAscensionToItsConventionalRange();
    }
}