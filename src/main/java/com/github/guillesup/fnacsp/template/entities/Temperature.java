package com.github.guillesup.fnacsp.template.entities;

/**
 * Air temperature at the site in degrees Celsius, used for the refraction correction.
 */
public final class Temperature extends Entity<Double> {
    /**
     * Lowest accepted temperature, in °C.
     */
    public static final double MIN_TEMP_CELSIUS = -89.2;
    /**
     * Highest accepted temperature, in °C.
     */
    public static final double MAX_TEMP_CELSIUS = 55.0;

    /**
     * Creates a validated temperature entity.
     *
     * @param celsius [-89.2, 55.0] °C
     * @throws RuntimeException if the temperature is NaN or out of range
     * @see <a href="https://en.wikipedia.org/wiki/List_of_weather_records#Lowest_temperatures_ever_recorded">
     * Lowest temperatures ever recorded</a>
     * @see <a href="https://en.wikipedia.org/wiki/List_of_weather_records#Highest_temperatures_ever_recorded">
     * Highest temperatures ever recorded</a>
     */
    public Temperature(double celsius) {
        super(celsius);
    }

    /**
     * Rejects NaN and values outside [-89.2, 55.0] °C.
     *
     * @throws RuntimeException if the value is rejected
     */
    @Override
    protected void assesInput() {
        if (Double.isNaN(this.t) || this.t < Temperature.MIN_TEMP_CELSIUS || this.t > Temperature.MAX_TEMP_CELSIUS)
            throw new EntityException(
                    "Temperature must be between [" + Temperature.MIN_TEMP_CELSIUS + ", "
                            + Temperature.MAX_TEMP_CELSIUS + "] °C");
    }
}