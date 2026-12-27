package com.github.guillesup.fnacsp.template.entities;

/**
 * Atmospheric pressure at the site in atmospheres, used for the refraction correction.
 */
public final class Pressure extends Entity<Double> {
    /**
     * Lowest accepted pressure, in atmospheres.
     */
    public static final double MIN_PRESS_IN_ATM = 0.85862324204293;
    /**
     * Highest accepted pressure, in atmospheres.
     */
    public static final double MAX_PRESS_IN_ATM = 1.0696274364668;

    /**
     * Creates a validated pressure entity.
     *
     * @param atm [0.85862324204293, 1.0696274364668] atm
     * @throws RuntimeException if the pressure is NaN or out of range
     * @see <a href="https://en.wikipedia.org/wiki/Atmospheric_pressure#Records">Atmospheric pressure records</a>
     */
    public Pressure(double atm) {
        super(atm);
    }

    /**
     * Rejects NaN and values outside [0.85862324204293, 1.0696274364668] atm.
     *
     * @throws RuntimeException if the value is rejected
     */
    @Override
    protected void assesInput() {
        if (Double.isNaN(this.t) || this.t < Pressure.MIN_PRESS_IN_ATM || this.t > Pressure.MAX_PRESS_IN_ATM)
            throw new EntityException(
                    "Pressure must be between [" + Pressure.MIN_PRESS_IN_ATM + ", "
                            + Pressure.MAX_PRESS_IN_ATM + "] atm");

    }
}