package com.github.guillesup.fnacsp.template.algorithms.factory;

import com.github.guillesup.fnacsp.template.algorithms.Algorithm;
import com.github.guillesup.fnacsp.template.entities.Entity;
import com.github.guillesup.fnacsp.template.entities.factory.EntityFactory;

import java.io.Serial;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Creates {@link Algorithm} instances from their simple class names (Factory pattern). Inputs are validated through
 * {@link EntityFactory}, and each algorithm's constructor is looked up once, then cached.
 */
public final class AlgorithmFactory {

    // Reflective lookups are costly, and a series asks for the same algorithm once per instant
    private static final Map<String, Constructor<? extends Algorithm>> CONSTRUCTORS = new ConcurrentHashMap<>();

    /**
     * Prevents other classes from instantiating the class.
     * This is useful when a class wants to control all calls to create new instances of itself.
     */
    private AlgorithmFactory() {
    }

    /**
     * Creates an algorithm for one instant at one site. It is not computed yet: call {@link Algorithm#compute()}.
     *
     * @param algorithmClassName Valid names are any Algorithm subclass
     * @param zonedDateTime      From 2010 to 2110 at UTC
     * @param longitude          [0, 2PI] rad
     * @param latitude           [-PI/2,PI/2] rad
     * @param pressure           [0.85862324204293, 1.0696274364668] atm
     * @param temperature        [-89.2, 55.0] °C
     * @return A concrete instance of Algorithm subclass
     * @throws RuntimeException if the name is null, unknown or not a usable algorithm, or an input is out of range
     */
    public static Algorithm createInstance(String algorithmClassName, ZonedDateTime zonedDateTime, double longitude,
                                           double latitude, double pressure, double temperature) {
        Constructor<? extends Algorithm> constructor = cachedConstructor(algorithmClassName);

        return instantiate(constructor,
                EntityFactory.createInstance("Time", zonedDateTime),
                EntityFactory.createInstance("Longitude", longitude),
                EntityFactory.createInstance("Latitude", latitude),
                EntityFactory.createInstance("Pressure", pressure),
                EntityFactory.createInstance("Temperature", temperature));
    }

    /**
     * For many instants at one site: the site values are validated once and their entities shared by every instance.
     *
     * @param algorithmClassName Valid names are any Algorithm subclass
     * @param longitude          [0, 2PI] rad
     * @param latitude           [-PI/2,PI/2] rad
     * @param pressure           [0.85862324204293, 1.0696274364668] atm
     * @param temperature        [-89.2, 55.0] °C
     * @return A function creating the algorithm for an instant from 2010 to 2110 at UTC; it throws a
     * {@link RuntimeException} for an instant out of range
     * @throws RuntimeException if the name is null, unknown or not a usable algorithm, or a site value is out of range
     */
    public static Function<ZonedDateTime, Algorithm> forSite(String algorithmClassName, double longitude,
                                                             double latitude, double pressure, double temperature) {
        Constructor<? extends Algorithm> constructor = cachedConstructor(algorithmClassName);
        Entity longitudeEntity = EntityFactory.createInstance("Longitude", longitude);
        Entity latitudeEntity = EntityFactory.createInstance("Latitude", latitude);
        Entity pressureEntity = EntityFactory.createInstance("Pressure", pressure);
        Entity temperatureEntity = EntityFactory.createInstance("Temperature", temperature);

        return zonedDateTime -> instantiate(constructor, EntityFactory.createInstance("Time", zonedDateTime),
                longitudeEntity, latitudeEntity, pressureEntity, temperatureEntity);
    }

    /**
     * Returns the algorithm's constructor, looking it up on first use. Failed lookups are not cached.
     *
     * @param algorithmClassName simple name of a class in the package of {@link Algorithm}
     * @return the constructor taking the five entities
     * @throws AlgorithmFactoryException if the name is null or the lookup fails
     */
    private static Constructor<? extends Algorithm> cachedConstructor(String algorithmClassName) {
        if (algorithmClassName == null) {
            throw new AlgorithmFactoryException("Algorithm class name not found: null");
        }
        return CONSTRUCTORS.computeIfAbsent(algorithmClassName, AlgorithmFactory::findConstructor);
    }

    /**
     * Looks up, by reflection, the public constructor taking the five entities.
     *
     * @param algorithmClassName simple name of a class in the package of {@link Algorithm}
     * @return the constructor
     * @throws AlgorithmFactoryException if there is no such class, it is not an Algorithm subclass, or it lacks that
     *                                   constructor
     */
    private static Constructor<? extends Algorithm> findConstructor(String algorithmClassName) {
        String canonicalName = Algorithm.class.getPackage().getName() + "." + algorithmClassName;
        Class<?> clazz;

        try {
            clazz = Class.forName(canonicalName);
        } catch (ClassNotFoundException e) {
            throw new AlgorithmFactoryException("Algorithm class name not found: " + e, e);
        }

        if (!Algorithm.class.isAssignableFrom(clazz)) {
            throw new AlgorithmFactoryException("Is not an Algorithm subclass");
        }

        try {
            return clazz.asSubclass(Algorithm.class)
                    .getConstructor(Entity.class, Entity.class, Entity.class, Entity.class, Entity.class);
        } catch (NoSuchMethodException e) {
            throw new AlgorithmFactoryException("Algorithm class constructor not found: " + e, e);
        }
    }

    /**
     * Calls the constructor. The entities share one type, so the compiler cannot detect swapped arguments.
     *
     * @param constructor constructor of the algorithm
     * @param time        Time entity
     * @param longitude   Longitude entity
     * @param latitude    Latitude entity
     * @param pressure    Pressure entity
     * @param temperature Temperature entity
     * @return the new algorithm, not yet computed
     * @throws AlgorithmFactoryException if the constructor cannot be invoked or fails
     */
    private static Algorithm instantiate(Constructor<? extends Algorithm> constructor, Entity time, Entity longitude,
                                         Entity latitude, Entity pressure, Entity temperature) {
        try {
            return constructor.newInstance(time, longitude, latitude, pressure, temperature);
        } catch (IllegalAccessException e) {
            throw new AlgorithmFactoryException("Illegal Access Exception: " + e, e);
        } catch (InstantiationException e) {
            throw new AlgorithmFactoryException("Instantiation Exception: " + e, e);
        } catch (InvocationTargetException e) {
            throw new AlgorithmFactoryException("Invocation Target Exception: " + e, e);
        }
    }

    /**
     * Returns an array with the valid algorithms classes' names. The list is maintained by hand, so a new algorithm
     * must be added to it.
     *
     * @return a new array of simple class names
     */
    static String[] getClassNames() {
        return new String[]{"AlgorithmOne", "AlgorithmTwo", "AlgorithmThree", "AlgorithmFour", "AlgorithmFive"};
    }
}

// Package-private exception intentionally co-located with AlgorithmFactory.
@SuppressWarnings("PMD.TypeNameMismatch")
class AlgorithmFactoryException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new runtime exception with the specified detail message.
     * The cause is not initialized, and may subsequently be initialized by a
     * call to {@link #initCause}.
     *
     * @param message the detail message. The detail message is saved for
     *                later retrieval by the {@link #getMessage()} method.
     */
    AlgorithmFactoryException(String message) {
        super(message);
    }

    AlgorithmFactoryException(String message, Throwable cause) {
        super(message, cause);
    }
}