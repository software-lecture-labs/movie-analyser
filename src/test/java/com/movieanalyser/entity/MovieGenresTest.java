package com.movieanalyser.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MovieGenresTest {

    @Test
    void createKeepsGenresInFixedOrderWithoutDuplicates() {
        Movie movie = Movie.create("Parazit", "Bong Joon-ho", 2019, null, null,
                List.of(Genre.THRILLER, Genre.DRAMA, Genre.THRILLER));

        assertEquals(List.of(Genre.DRAMA, Genre.THRILLER), movie.getGenres());
    }

    @Test
    void createWithoutGenresHasNoGenres() {
        assertTrue(Movie.create("Vizontele", "Yılmaz Erdoğan", 2001, null, null).getGenres().isEmpty());
        assertTrue(Movie.create("Vizontele", "Yılmaz Erdoğan", 2001, null, null, null).getGenres().isEmpty());
    }

    @Test
    void genresCannotBeChangedFromOutside() {
        Movie movie = Movie.create("Mustang", "Deniz Gamze Ergüven", 2015, null, null, List.of(Genre.DRAMA));

        List<Genre> genres = movie.getGenres();
        assertThrows(UnsupportedOperationException.class, () -> genres.add(Genre.COMEDY));
    }
}
