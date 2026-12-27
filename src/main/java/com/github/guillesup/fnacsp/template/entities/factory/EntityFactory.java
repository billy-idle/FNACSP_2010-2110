package com.github.guillesup.fnacsp.template.entities.factory;

import com.github.guillesup.fnacsp.template.entities.Entity;

import java.io.Serial;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Creates {@link Entity} instances from their simple class names (Factory pattern). Each constructor is looked up
 * once, then cached.
 */
public class EntityFactory {

    // Reflective lookups are costly, and a series asks for the same entities once per instant
    private static final Map<String, Constructor<? extends Entity>> CONSTRUCTORS = new ConcurrentHashMap<>();

    /**
     * Prevents other classes from instantiating the class.
     * This is useful when a class wants to control all calls to create new instances of itself.
     */
    private EntityFactory() {
    }

    /**
     * Creates an entity, which validates the value.
     *
     * @param entity simple class name of an Entity subclass, such as {@code Latitude}
     * @param value  a {@code Double} (or boxed primitive widening to {@code double}) for a {@code double} constructor,
     *               or a {@code ZonedDateTime} for {@code Time}
     * @return the new entity
     * @throws RuntimeException if the name is null or unknown, or the value is not accepted
     */
    public static Entity createInstance(String entity, Object value) {
        Constructor<? extends Entity> constructor = cachedConstructor(entity);

        try {
            return constructor.newInstance(value);
        } catch (IllegalAccessException e) {
            throw new EntityFactoryException("Illegal Access Exception: " + e, e);
        } catch (InstantiationException e) {
            throw new EntityFactoryException("Instantiation Exception: " + e, e);
        } catch (InvocationTargetException e) {
            throw new EntityFactoryException("*Check the input value!* Invocation Target Exception: " + e, e);
        }
    }

    /**
     * Returns the entity's constructor, looking it up on first use. Failed lookups are not cached.
     *
     * @param entity simple class name
     * @return the constructor
     * @throws EntityFactoryException if the name is null or the lookup fails
     */
    private static Constructor<? extends Entity> cachedConstructor(String entity) {
        if (entity == null) {
            throw new EntityFactoryException("Entity Class name not found: null");
        }
        return CONSTRUCTORS.computeIfAbsent(entity, EntityFactory::findConstructor);
    }

    /**
     * Looks up, by reflection, the public constructor taking a {@code double}, or else a {@code ZonedDateTime}.
     *
     * @param entity simple name of a class in the package of {@link Entity}
     * @return the constructor
     * @throws EntityFactoryException if there is no such class, it is not an Entity subclass, or it has neither
     *                                constructor
     */
    private static Constructor<? extends Entity> findConstructor(String entity) {
        String canonicalName = Entity.class.getPackage().getName() + "." + entity;
        Class<?> clazz;

        try {
            clazz = Class.forName(canonicalName);
        } catch (ClassNotFoundException e) {
            throw new EntityFactoryException("Entity Class name not found: " + e, e);
        }

        if (!Entity.class.isAssignableFrom(clazz)) {
            throw new EntityFactoryException("Is not an Entity subclass");
        }

        Class<? extends Entity> entityClass = clazz.asSubclass(Entity.class);

        try {
            return entityClass.getConstructor(double.class);
        } catch (NoSuchMethodException e) {
            try {
                return entityClass.getConstructor(ZonedDateTime.class);
            } catch (NoSuchMethodException e1) {
                throw new EntityFactoryException("Entity Class constructor not found: " + e1, e1); // NOPMD PreserveStackTrace - outer probe exception e is not the cause
            }
        }
    }

    /**
     * Returns an array with the valid entities classes' names. The list is maintained by hand.
     *
     * @return a new array of simple class names
     */
    public static String[] getClasses() {
        return new String[]{"Time", "Longitude", "Latitude", "Temperature", "Pressure"};
    }
}

/**
 * Thrown when an entity cannot be created.
 */
// Package-private exception intentionally co-located with EntityFactory.
@SuppressWarnings("PMD.TypeNameMismatch")
class EntityFactoryException extends RuntimeException {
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
    EntityFactoryException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given detail message and cause.
     *
     * @param message description of the failure
     * @param cause   underlying exception
     */
    EntityFactoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
