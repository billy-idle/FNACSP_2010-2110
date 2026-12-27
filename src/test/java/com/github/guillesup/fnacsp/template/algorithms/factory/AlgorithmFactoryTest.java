package com.github.guillesup.fnacsp.template.algorithms.factory;

import com.github.guillesup.fnacsp.template.algorithms.Algorithm;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class AlgorithmFactoryTest {

    // All values differ, so that swapped arguments are detected
    private static final ZonedDateTime TIME = ZonedDateTime.of(2020, 1, 25, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final double LONGITUDE = 0.21787;
    private static final double LATITUDE = 0.73117;
    private static final double PRESSURE = 1.0;
    private static final double TEMPERATURE = 20.0;

    @Rule
    public final ExpectedException thrown = ExpectedException.none();

    @Test
    public void createInstance_ShouldReturnTheNamedAlgorithmWithItsArgumentsInOrder() {
        for (String name : AlgorithmFactory.getClassNames()) {
            Algorithm algorithm = createInstance(name, LONGITUDE);

            assertEquals(name, algorithm.getClass().getSimpleName());
            assertEquals(name, TIME, algorithm.getZonedDateTime());
            assertEquals(name, LONGITUDE, algorithm.getLongitude(), 0.0);
            assertEquals(name, LATITUDE, algorithm.getLatitude(), 0.0);
            assertEquals(name, PRESSURE, algorithm.getPressure(), 0.0);
            assertEquals(name, TEMPERATURE, algorithm.getTemperature(), 0.0);
        }
    }

    @Test
    public void createInstanceOfAlgorithm_ShouldThrowAlgorithmFactoryException() {
        thrown.expect(AlgorithmFactoryException.class);
        thrown.expectMessage("Algorithm class constructor not found");

        createInstance("Algorithm", LONGITUDE);
    }

    @Test
    public void createInstanceOfUnknownAlgorithm_ShouldThrowAlgorithmFactoryException() {
        thrown.expect(AlgorithmFactoryException.class);
        thrown.expectMessage("Algorithm class name not found");
        thrown.expectCause(instanceOf(ClassNotFoundException.class));

        createInstance("UnknownAlgorithm", LONGITUDE);
    }

    @Test
    public void createInstanceWithInvalidInput_ShouldThrowEntityFactoryException() {
        // EntityFactoryException is package-private, so only its supertype and message can be checked here
        thrown.expect(RuntimeException.class);
        thrown.expectMessage("Check the input value!");

        createInstance("AlgorithmFive", -1.0);
    }

    @Test
    public void getClassNames_ShouldListEveryAlgorithm() {
        String[] classNames =
                new String[]{"AlgorithmOne", "AlgorithmTwo", "AlgorithmThree", "AlgorithmFour", "AlgorithmFive"};
        assertArrayEquals(classNames, AlgorithmFactory.getClassNames());
    }

    private static Algorithm createInstance(String name, double longitude) {
        return AlgorithmFactory.createInstance(name, TIME, longitude, LATITUDE, PRESSURE, TEMPERATURE);
    }
}
