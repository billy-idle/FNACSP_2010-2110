package com.github.guillesup.fnacsp.template.entities;

/**
 * Geographical longitude of the site in radians, measured east of Greenwich.
 */
public final class Longitude extends Entity<Double> {
    /**
     * Highest accepted longitude, in radians.
     */
    public static final double MAX_LONGITUDE_RAD = 6.28318530717959;
    /**
     * Lowest accepted longitude, in radians.
     */
    public static final double MIN_LONGITUDE_RAD = 0.0;

    /**
     * Creates a validated longitude entity.
     *
     * @param angle [0, 2PI] rad
     * @throws RuntimeException if the angle is NaN or out of range
     */
    public Longitude(double angle) {
        super(angle);
    }

    /**
     * Rejects NaN and values outside [0, 2PI] rad.
     *
     * @throws RuntimeException if the value is rejected
     */
    @Override
    protected void assesInput() {
        if (Double.isNaN(this.t) || this.t < Longitude.MIN_LONGITUDE_RAD || this.t > Longitude.MAX_LONGITUDE_RAD) {
            throw new EntityException(
                    "Longitude must be between [" + Longitude.MIN_LONGITUDE_RAD + ", "
                            + Longitude.MAX_LONGITUDE_RAD + "] rad");
        }
    }
}
