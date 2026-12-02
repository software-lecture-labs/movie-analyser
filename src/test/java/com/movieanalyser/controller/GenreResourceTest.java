package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.movieanalyser.dto.GenreResponse;
import com.movieanalyser.entity.Genre;
import java.util.List;
import org.junit.jupiter.api.Test;

class GenreResourceTest {

    @Test
    void listsEveryGenreWithCodeAndTurkishLabelInFixedOrder() {
        List<GenreResponse> genres = new GenreResource().list();

        assertEquals(Genre.values().length, genres.size());
        assertEquals(new GenreResponse("drama", "Dram"), genres.get(0));
        assertEquals(new GenreResponse("science_fiction", "Bilim Kurgu"),
                genres.get(Genre.SCIENCE_FICTION.ordinal()));
    }
}
