package com.movieanalyser.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GenreTest {

    @Test
    void codesAreLowerCaseNames() {
        assertEquals("drama", Genre.DRAMA.code());
        assertEquals("science_fiction", Genre.SCIENCE_FICTION.code());
    }

    @Test
    void labelsAreTurkish() {
        assertEquals("Dram", Genre.DRAMA.label());
        assertEquals("Bilim Kurgu", Genre.SCIENCE_FICTION.label());
    }

    @Test
    void fromAcceptsCodeIgnoringCaseAndSpaces() {
        assertEquals(Genre.DRAMA, Genre.fromCode(" Drama "));
        assertEquals(Genre.SCIENCE_FICTION, Genre.fromCode("SCIENCE_FICTION"));
    }

    @Test
    void fromRejectsUnknownCodeAndListsOptions() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> Genre.fromCode("korku-gerilim"));

        assertTrue(e.getMessage().contains("drama"), e.getMessage());
        assertTrue(e.getMessage().contains("korku-gerilim"), e.getMessage());
    }

    @Test
    void fromRejectsMissingCode() {
        assertThrows(IllegalArgumentException.class, () -> Genre.fromCode(null));
        assertThrows(IllegalArgumentException.class, () -> Genre.fromCode(" "));
    }
}
