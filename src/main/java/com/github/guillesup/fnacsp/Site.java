package com.github.guillesup.fnacsp;

/**
 * Where the sun is observed from, and the air conditions there. Values are validated on creation, so an instance
 * always holds accepted ones.
 *
 * @param longitude   east of Greenwich, [0, 2PI] rad; western longitudes are 2PI minus their size
 * @param latitude    [-PI/2, PI/2] rad, positive to the north
 * @param pressure    [0.85862324204293, 1.0696274364668] atm, used for the refraction correction
 * @param temperature [-89.2, 55.0] °C, used for the refraction correction
 */
public record Site(double longitude, double latitude, double pressure, double temperature) {

    public static final double MIN_LONGITUDE_RAD = 0.0;
    public static final double MAX_LONGITUDE_RAD = Algorithm.PI2;
    public static final double MIN_LATITUDE_RAD = -Algorithm.PIM;
    public static final double MAX_LATITUDE_RAD = Algorithm.PIM;
    public static final double MIN_PRESS_IN_ATM = 0.85862324204293;
    public static final double MAX_PRESS_IN_ATM = 1.0696274364668;
    public static final double MIN_TEMP_CELSIUS = -89.2;
    public static final double MAX_TEMP_CELSIUS = 55.0;

    /**
     * Validates that every value is within its accepted range.
     *
     * @throws IllegalArgumentException if a value is NaN or out of range
     */
    public Site {
        requireInRange("Longitude", longitude, MIN_LONGITUDE_RAD, MAX_LONGITUDE_RAD, "rad");
        requireInRange("Latitude", latitude, MIN_LATITUDE_RAD, MAX_LATITUDE_RAD, "rad");
        requireInRange("Pressure", pressure, MIN_PRESS_IN_ATM, MAX_PRESS_IN_ATM, "atm");
        requireInRange("Temperature", temperature, MIN_TEMP_CELSIUS, MAX_TEMP_CELSIUS, "°C");
    }

    private static void requireInRange(String name, double value, double min, double max, String unit) {
        if (Double.isNaN(value) || value < min || value > max) {
            throw new IllegalArgumentException(
                    name + " must be between [" + min + ", " + max + "] " + unit + ", but was " + value);
        }
    }
}
