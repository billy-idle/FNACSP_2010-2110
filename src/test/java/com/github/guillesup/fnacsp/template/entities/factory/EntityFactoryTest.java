package com.github.guillesup.fnacsp.template.entities.factory;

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
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityFactoryTest {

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
                Time.class, EntityFactory.createInstance("Time", Time.BEGINNING_TIME_INTERVAL).getClass());
    }

    @Test
    void getClasses() {
        String[] classNames = new String[]{"Time", "Longitude", "Latitude", "Temperature", "Pressure"};
        assertArrayEquals(classNames, EntityFactory.getClasses());
    }
}