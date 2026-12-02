package com.movieanalyser.controller;

import com.movieanalyser.dto.GenreResponse;
import com.movieanalyser.entity.Genre;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Arrays;
import java.util.List;

/**
 * Film türleri: {@code GET /api/genres}. Film formu ve tür filtresi seçenekleri buradan alır.
 */
@Path("/genres")
@Produces(MediaType.APPLICATION_JSON)
public class GenreResource {

    /** Tüm türler, her zaman aynı sırada. */
    @GET
    public List<GenreResponse> list() {
        return Arrays.stream(Genre.values())
                .map(genre -> new GenreResponse(genre.code(), genre.label()))
                .toList();
    }
}
