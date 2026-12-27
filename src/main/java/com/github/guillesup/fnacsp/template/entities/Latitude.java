package com.github.guillesup.fnacsp.template.entities;

/**
 * Geographical latitude of the site in radians, positive to the north.
 */
public final class Latitude extends Entity<Double> {
    /**
     * Highest accepted latitude, in radians.
     */
    public static final double MAX_LATITUDE_RAD = 1.57079632679490;
    /**
     * Lowest accepted latitude, in radians.
     */
    public static final double MIN_LATITUDE_RAD = -1.57079632679490;

    /**
     * Creates a validated latitude entity.
     *
     * @param angle [-PI/2, PI/2] rad
     * @throws RuntimeException if the angle is NaN or out of range
     */
    public Latitude(double angle) {
        super(angle);
    }

    /**
     * Rejects NaN and values outside [-PI/2, PI/2] rad.
     *
     * @throws RuntimeException if the value is rejected
     */
    @Override
    protected void assesInput() {
        if (Double.isNaN(this.t) || this.t < Latitude.MIN_LATITUDE_RAD || this.t > Latitude.MAX_LATITUDE_RAD) {
            throw new EntityException(
                    "Latitude must be between [" + Latitude.MIN_LATITUDE_RAD + ", "
                            + Latitude.MAX_LATITUDE_RAD + "] rad");
        }
    }
}