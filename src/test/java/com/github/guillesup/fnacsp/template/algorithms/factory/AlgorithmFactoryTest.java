package com.github.guillesup.fnacsp.template.algorithms.factory;

import com.github.guillesup.fnacsp.template.algorithms.Algorithm;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgorithmFactoryTest {

    private static final String ALGORITHM_FIVE = "AlgorithmFive";
    private static final String CLASS_NAME_NOT_FOUND = "Algorithm class name not found";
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
        assertTrue(thrown.getMessage().contains(CLASS_NAME_NOT_FOUND));
        assertInstanceOf(ClassNotFoundException.class, thrown.getCause());
    }

    @Test
    void createInstanceWithInvalidInput_ShouldThrowEntityFactoryException() {
        // EntityFactoryException is package-private, so only its supertype and message can be checked here
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> createInstance(ALGORITHM_FIVE, -1.0));
        assertTrue(thrown.getMessage().contains("Check the input value!"));
    }

    @Test
    void forSite_ShouldReturnTheNamedAlgorithmWithItsArgumentsInOrder() {
        for (String name : AlgorithmFactory.getClassNames()) {
            Algorithm algorithm =
                    AlgorithmFactory.forSite(name, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE).apply(TIME);

            assertEquals(name, algorithm.getClass().getSimpleName());
            assertEquals(TIME, algorithm.getZonedDateTime(), name);
            assertEquals(LONGITUDE, algorithm.getLongitude(), 0.0, name);
            assertEquals(LATITUDE, algorithm.getLatitude(), 0.0, name);
            assertEquals(PRESSURE, algorithm.getPressure(), 0.0, name);
            assertEquals(TEMPERATURE, algorithm.getTemperature(), 0.0, name);
        }
    }

    @Test
    void forSiteWithInvalidSite_ShouldThrowBeforeAnyInstantIsAsked() {
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> AlgorithmFactory.forSite(ALGORITHM_FIVE, -1.0, LATITUDE, PRESSURE, TEMPERATURE));
        assertTrue(thrown.getMessage().contains("Check the input value!"));
    }

    @Test
    void forSite_ShouldCreateIndependentInstancesForMultipleInstants() {
        ZonedDateTime later = TIME.plusHours(12);
        Function<ZonedDateTime, Algorithm> algorithmAt =
                AlgorithmFactory.forSite(ALGORITHM_FIVE, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);

        Algorithm first = algorithmAt.apply(TIME);
        Algorithm second = algorithmAt.apply(later);
        assertNotSame(first, second);

        assertEquals(TIME, first.getZonedDateTime());
        assertEquals(later, second.getZonedDateTime());
        assertEquals(LONGITUDE, first.getLongitude(), 0.0);
        assertEquals(LATITUDE, first.getLatitude(), 0.0);
        assertEquals(PRESSURE, first.getPressure(), 0.0);
        assertEquals(TEMPERATURE, first.getTemperature(), 0.0);
        assertEquals(LONGITUDE, second.getLongitude(), 0.0);
        assertEquals(LATITUDE, second.getLatitude(), 0.0);
        assertEquals(PRESSURE, second.getPressure(), 0.0);
        assertEquals(TEMPERATURE, second.getTemperature(), 0.0);

        Algorithm expectedFirst =
                AlgorithmFactory.createInstance(ALGORITHM_FIVE, TIME, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);
        Algorithm expectedSecond =
                AlgorithmFactory.createInstance(ALGORITHM_FIVE, later, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);

        first.compute();
        second.compute();
        expectedFirst.compute();
        expectedSecond.compute();

        assertEquals(expectedFirst.getZenith(), first.getZenith(), 0.0);
        assertEquals(expectedFirst.getAzimuth(), first.getAzimuth(), 0.0);
        assertEquals(expectedSecond.getZenith(), second.getZenith(), 0.0);
        assertEquals(expectedSecond.getAzimuth(), second.getAzimuth(), 0.0);
    }

    @Test
    void forSiteOfUnknownAlgorithm_ShouldThrowBeforeAnyInstantIsAsked() {
        AlgorithmFactoryException thrown = assertThrows(AlgorithmFactoryException.class,
                () -> AlgorithmFactory.forSite("UnknownAlgorithm", LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE));
        assertTrue(thrown.getMessage().contains(CLASS_NAME_NOT_FOUND));
        assertInstanceOf(ClassNotFoundException.class, thrown.getCause());
    }

    @Test
    void forSiteOfAlgorithm_ShouldThrowBeforeAnyInstantIsAsked() {
        AlgorithmFactoryException thrown = assertThrows(AlgorithmFactoryException.class,
                () -> AlgorithmFactory.forSite("Algorithm", LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE));
        assertTrue(thrown.getMessage().contains("Algorithm class constructor not found"));
    }

    @Test
    void forSiteOfNonAlgorithmClass_ShouldThrowBeforeAnyInstantIsAsked() {
        AlgorithmFactoryException thrown = assertThrows(AlgorithmFactoryException.class,
                () -> AlgorithmFactory.forSite("AlgorithmTest", LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE));
        assertTrue(thrown.getMessage().contains("Is not an Algorithm subclass"));
    }

    @Test
    void forSiteWithInvalidInstant_ShouldThrowWhenApplied() {
        Function<ZonedDateTime, Algorithm> algorithmAt =
                AlgorithmFactory.forSite(ALGORITHM_FIVE, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE);
        ZonedDateTime outOfRange = ZonedDateTime.of(2009, 12, 31, 23, 59, 0, 0, ZoneOffset.UTC);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> algorithmAt.apply(outOfRange));
        assertTrue(thrown.getMessage().contains("Check the input value!"));
    }

    @Test
    void createInstanceAndForSiteWithNullName_ShouldThrowAlgorithmFactoryException() {
        AlgorithmFactoryException fromCreate = assertThrows(AlgorithmFactoryException.class,
                () -> createInstance(null, LONGITUDE));
        assertTrue(fromCreate.getMessage().contains(CLASS_NAME_NOT_FOUND));

        AlgorithmFactoryException fromForSite = assertThrows(AlgorithmFactoryException.class,
                () -> AlgorithmFactory.forSite(null, LONGITUDE, LATITUDE, PRESSURE, TEMPERATURE));
        assertTrue(fromForSite.getMessage().contains(CLASS_NAME_NOT_FOUND));
    }

    @Test
    void getClassNames_ShouldListEveryAlgorithm() {
        String[] classNames =
                new String[]{"AlgorithmOne", "AlgorithmTwo", "AlgorithmThree", "AlgorithmFour", ALGORITHM_FIVE};
        assertArrayEquals(classNames, AlgorithmFactory.getClassNames());
    }

    private static Algorithm createInstance(String name, double longitude) {
        return AlgorithmFactory.createInstance(name, TIME, longitude, LATITUDE, PRESSURE, TEMPERATURE);
    }
}
