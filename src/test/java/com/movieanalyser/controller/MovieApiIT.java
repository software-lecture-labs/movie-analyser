package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.movieanalyser.support.ApiSupport;
import jakarta.json.JsonObject;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Film uç noktalarını çalışan uygulamaya karşı dener. */
class MovieApiIT {

    private static final String MISSING_ID = "507f1f77bcf86cd799439011";

    private String movieId;

    @BeforeAll
    static void applicationIsUp() throws Exception {
        ApiSupport.waitUntilReady();
    }

    @AfterEach
    void cleanup() {
        if (movieId != null) {
            ApiSupport.deleteMovie(movieId);
        }
    }

    @Test
    void createThenGetAndSearch() throws Exception {
        String title = "IT " + UUID.randomUUID();
        HttpResponse<String> created = ApiSupport.send("POST", "/movies", movieJson(title));

        assertEquals(201, created.statusCode());
        JsonObject body = ApiSupport.json(created.body());
        movieId = body.getString("id");
        assertEquals(title, body.getString("title"));
        assertEquals(0, body.getInt("ratingCount"));
        assertTrue(created.headers().firstValue("location").orElse("").endsWith("/movies/" + movieId));

        HttpResponse<String> fetched = ApiSupport.send("GET", "/movies/" + movieId, null);
        assertEquals(200, fetched.statusCode());
        assertEquals(title, ApiSupport.json(fetched.body()).getString("title"));

        HttpResponse<String> found = ApiSupport.send("GET", "/movies/search?q=" + ApiSupport.query(title), null);
        assertEquals(200, found.statusCode());
        assertTrue(found.body().contains(title));
    }

    @Test
    void missingMovieIs404() throws Exception {
        HttpResponse<String> response = ApiSupport.send("GET", "/movies/" + MISSING_ID, null);

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Film bulunamadı"));
    }

    @Test
    void blankTitleIs400() throws Exception {
        HttpResponse<String> response = ApiSupport.send("POST", "/movies", movieJson(" "));

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("title: boş olamaz"));
    }

    private static String movieJson(String title) {
        return "{\"title\":\"" + title + "\",\"director\":\"Nolan\",\"releaseYear\":2010}";
    }
}
