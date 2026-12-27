package com.github.guillesup.fnacsp.template.entities.factory;

import com.github.guillesup.fnacsp.template.entities.Entity;
import com.github.guillesup.fnacsp.template.entities.Latitude;
import com.github.guillesup.fnacsp.template.entities.Longitude;
import com.github.guillesup.fnacsp.template.entities.Pressure;
import com.github.guillesup.fnacsp.template.entities.Temperature;
import com.github.guillesup.fnacsp.template.entities.Time;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityFactoryTest {

    private static final String TIME_ENTITY = "Time";

    @Test
    void createInstanceOfEntity_ShouldThrowEntityFactoryException() {
        assertThrows(EntityFactoryException.class, () -> EntityFactory.createInstance("Entity", new Object()));
    }

    @Test
    void createInstanceOfUnknownEntity_ShouldThrowEntityFactoryException() {
        assertThrows(EntityFactoryException.class,
                () -> EntityFactory.createInstance("UnknownEntity", new Object()));
    }

    @Test
    void createInstanceWithInvalidValue_ShouldChainTheValidationException() {
        EntityFactoryException thrown = assertThrows(EntityFactoryException.class,
                () -> EntityFactory.createInstance("Latitude", Double.NaN));
        InvocationTargetException cause = assertInstanceOf(InvocationTargetException.class, thrown.getCause());
        // EntityException is package-private in another package
        assertNotNull(cause.getCause());
        assertEquals("EntityException", cause.getCause().getClass().getSimpleName());
    }

    @Test
    void createInstanceOfLatitude() {
        assertEquals(Latitude.class,
                EntityFactory.createInstance("Latitude", Latitude.MIN_LATITUDE_RAD).getClass());
    }

    @Test
    void createInstanceOfLongitude() {
        assertEquals(Longitude.class,
                EntityFactory.createInstance("Longitude", Longitude.MIN_LONGITUDE_RAD).getClass());
    }

    @Test
    void createInstanceOfPressure() {
        assertEquals(Pressure.class,
                EntityFactory.createInstance("Pressure", Pressure.MIN_PRESS_IN_ATM).getClass());
    }

    @Test
    void createInstanceOfTemperature() {
        assertEquals(Temperature.class,
                EntityFactory.createInstance("Temperature", Temperature.MIN_TEMP_CELSIUS).getClass());
    }

    @Test
    void createInstanceOfTime() {
        assertEquals(
                Time.class, EntityFactory.createInstance(TIME_ENTITY, Time.BEGINNING_TIME_INTERVAL).getClass());
    }

    @Test
    void createInstanceOfNull_ShouldThrowEntityFactoryException() {
        EntityFactoryException thrown = assertThrows(EntityFactoryException.class,
                () -> EntityFactory.createInstance(null, 0.0));
        assertTrue(thrown.getMessage().contains("Entity Class name not found"));
    }

    @Test
    void createInstanceOfNonEntityClass_ShouldThrowEntityFactoryException() {
        EntityFactoryException thrown = assertThrows(EntityFactoryException.class,
                () -> EntityFactory.createInstance("EntityException", 0.0));
        assertTrue(thrown.getMessage().contains("Is not an Entity subclass"));
    }

    @Test
    void createInstanceOfTimeRepeatedly_ShouldReturnDistinctValidatedInstances() {
        Entity first = EntityFactory.createInstance(TIME_ENTITY, Time.BEGINNING_TIME_INTERVAL);
        Entity second = EntityFactory.createInstance(TIME_ENTITY, Time.END_TIME_INTERVAL);

        assertNotSame(first, second);
        assertEquals(Time.BEGINNING_TIME_INTERVAL, first.getT());
        assertEquals(Time.END_TIME_INTERVAL, second.getT());
        assertThrows(EntityFactoryException.class,
                () -> EntityFactory.createInstance(TIME_ENTITY, Time.BEGINNING_TIME_INTERVAL.minusSeconds(1)));
    }

    @Test
    void getClasses() {
        String[] classNames = new String[]{TIME_ENTITY, "Longitude", "Latitude", "Temperature", "Pressure"};
        assertArrayEquals(classNames, EntityFactory.getClasses());
    }
}