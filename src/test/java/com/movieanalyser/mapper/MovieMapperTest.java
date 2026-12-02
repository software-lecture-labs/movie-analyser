package com.movieanalyser.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.movieanalyser.dto.MovieResponse;
import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Movie;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovieMapperTest {

    @Test
    void copiesAllPublicFields() {
        Movie movie = Movie.create("Inception", "Christopher Nolan", 2010, "Rüya içinde rüya", "https://x/p.jpg");

        MovieResponse response = MovieMapper.toResponse(movie);

        assertNull(response.id());
        assertEquals("Inception", response.title());
        assertEquals("Christopher Nolan", response.director());
        assertEquals(2010, response.releaseYear());
        assertEquals("Rüya içinde rüya", response.description());
        assertEquals("https://x/p.jpg", response.posterUrl());
        assertEquals(0.0, response.averageRating());
        assertEquals(0, response.ratingCount());
        assertEquals(List.of(), response.genres());
    }

    @Test
    void genresAreReturnedAsCodes() {
        Movie movie = Movie.create("Parazit", "Bong Joon-ho", 2019, null, null, List.of(Genre.THRILLER, Genre.DRAMA));

        assertEquals(List.of("drama", "thriller"), MovieMapper.toResponse(movie).genres());
    }
}
