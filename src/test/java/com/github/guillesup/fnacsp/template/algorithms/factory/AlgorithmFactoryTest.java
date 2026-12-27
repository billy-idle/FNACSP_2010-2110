package com.github.guillesup.fnacsp.template.algorithms.factory;

import com.github.guillesup.fnacsp.template.algorithms.Algorithm;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgorithmFactoryTest {

    // All values differ, so that swapped arguments are detected
    private static final ZonedDateTime TIME = ZonedDateTime.of(2020, 1, 25, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final double LONGITUDE = 0.21787;
    private static final double LATITUDE = 0.73117;
    private static final double PRESSURE = 1.0;
    private static final double TEMPERATURE = 20.0;

    @Test
    void createInstance_ShouldReturnTheNamedAlgorithmWithItsArgumentsInOrder() {
        for (String name : AlgorithmFactory.getClassNames()) {
            Algorithm algorithm = createInstance(name, LONGITUDE);

            assertEquals(name, algorithm.getClass().getSimpleName());
            assertEquals(TIME, algorithm.getZonedDateTime(), name);
            assertEquals(LONGITUDE, algorithm.getLongitude(), 0.0, name);
            assertEquals(LATITUDE, algorithm.getLatitude(), 0.0, name);
            assertEquals(PRESSURE, algorithm.getPressure(), 0.0, name);
            assertEquals(TEMPERATURE, algorithm.getTemperature(), 0.0, name);
        }
    }

    @Test
    void createInstanceOfAlgorithm_ShouldThrowAlgorithmFactoryException() {
        AlgorithmFactoryException thrown = assertThrows(AlgorithmFactoryException.class,
                () -> createInstance("Algorithm", LONGITUDE));
        assertTrue(thrown.getMessage().contains("Algorithm class constructor not found"));
    }

    @Test
    void createInstanceOfUnknownAlgorithm_ShouldThrowAlgorithmFactoryException() {
        AlgorithmFactoryException thrown = assertThrows(AlgorithmFactoryException.class,
                () -> createInstance("UnknownAlgorithm", LONGITUDE));
        assertTrue(thrown.getMessage().contains("Algorithm class name not found"));
        assertInstanceOf(ClassNotFoundException.class, thrown.getCause());
    }

    @Test
    void createInstanceWithInvalidInput_ShouldThrowEntityFactoryException() {
        // EntityFactoryException is package-private, so only its supertype and message can be checked here
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> createInstance("AlgorithmFive", -1.0));
        assertTrue(thrown.getMessage().contains("Check the input value!"));
    }

    @Test
    void getClassNames_ShouldListEveryAlgorithm() {
        String[] classNames =
                new String[]{"AlgorithmOne", "AlgorithmTwo", "AlgorithmThree", "AlgorithmFour", "AlgorithmFive"};
        assertArrayEquals(classNames, AlgorithmFactory.getClassNames());
    }

    private static Algorithm createInstance(String name, double longitude) {
        return AlgorithmFactory.createInstance(name, TIME, longitude, LATITUDE, PRESSURE, TEMPERATURE);
    }
}
