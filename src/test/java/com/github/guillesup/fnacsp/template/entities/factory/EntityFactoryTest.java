package com.github.guillesup.fnacsp.template.entities.factory;

import com.github.guillesup.fnacsp.template.entities.Latitude;
import com.github.guillesup.fnacsp.template.entities.Longitude;
import com.github.guillesup.fnacsp.template.entities.Pressure;
import com.github.guillesup.fnacsp.template.entities.Temperature;
import com.github.guillesup.fnacsp.template.entities.Time;
import org.hamcrest.CustomTypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.lang.reflect.InvocationTargetException;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class EntityFactoryTest {

    @Rule
    public final ExpectedException thrown = ExpectedException.none();

    @Test(expected = EntityFactoryException.class)
    public void createInstanceOfEntity_ShouldThrowEntityFactoryException() {
        EntityFactory.createInstance("Entity", new Object());
    }

    @Test(expected = EntityFactoryException.class)
    public void createInstanceOfUnknownEntity_ShouldThrowEntityFactoryException() {
        EntityFactory.createInstance("UnknownEntity", new Object());
    }

    @Test
    public void createInstanceWithInvalidValue_ShouldChainTheValidationException() {
        thrown.expect(EntityFactoryException.class);
        thrown.expectCause(instanceOf(InvocationTargetException.class));
        // EntityException is package-private in another package
        thrown.expectCause(new CustomTypeSafeMatcher<Throwable>("caused by an EntityException") {
            @Override
            protected boolean matchesSafely(Throwable cause) {
                return "EntityException".equals(cause.getCause().getClass().getSimpleName());
            }
        });

        EntityFactory.createInstance("Latitude", Double.NaN);
    }

    @Test
    public void createInstanceOfLatitude() {
        assertEquals(Latitude.class,
                EntityFactory.createInstance("Latitude", Latitude.MIN_LATITUDE_RAD).getClass());
    }

    @Test
    public void createInstanceOfLongitude() {
        assertEquals(Longitude.class,
                EntityFactory.createInstance("Longitude", Longitude.MIN_LONGITUDE_RAD).getClass());
    }

    @Test
    public void createInstanceOfPressure() {
        assertEquals(Pressure.class,
                EntityFactory.createInstance("Pressure", Pressure.MIN_PRESS_IN_ATM).getClass());
    }

    @Test
    public void createInstanceOfTemperature() {
        assertEquals(Temperature.class,
                EntityFactory.createInstance("Temperature", Temperature.MIN_TEMP_CELSIUS).getClass());
    }

    @Test
    public void createInstanceOfTime() {
        assertEquals(
                Time.class, EntityFactory.createInstance("Time", Time.BEGINNING_TIME_INTERVAL).getClass());
    }

    @Test
    public void getClasses() {
        String[] classNames = new String[]{"Time", "Longitude", "Latitude", "Temperature", "Pressure"};
        assertArrayEquals(classNames, EntityFactory.getClasses());
    }
}