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

/**
 * Yorum uç noktalarını çalışan uygulamaya karşı dener.
 * Yorum ekleme, güncelleme ve silme filmin puanını aynı işlemde değiştirir.
 */
class ReviewApiIT {

    private static final String USER_ID = "507f1f77bcf86cd799439012";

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
    void reviewChangesAverageAndDuplicateIs409() throws Exception {
        movieId = createMovie();
        HttpResponse<String> created = ApiSupport.send("POST", "/reviews", reviewJson(movieId, 8, "ilk"));

        assertEquals(201, created.statusCode());
        String reviewId = ApiSupport.json(created.body()).getString("id");
        assertTrue(created.headers().firstValue("location").orElse("").endsWith("/reviews/" + reviewId));
        assertMovieRating(8.0, 1);

        HttpResponse<String> again = ApiSupport.send("POST", "/reviews", reviewJson(movieId, 9, "ikinci"));
        assertEquals(409, again.statusCode());
        assertTrue(again.body().contains("Bu kullanıcı bu filme zaten yorum yapmış"));

        HttpResponse<String> updated = ApiSupport.send("PUT", "/reviews/" + reviewId,
                "{\"rating\":10,\"comment\":\"guncel\"}");
        assertEquals(200, updated.statusCode());
        assertEquals(10, ApiSupport.json(updated.body()).getInt("rating"));
        assertMovieRating(10.0, 1);

        HttpResponse<String> list = ApiSupport.send("GET", "/movies/" + movieId + "/reviews", null);
        assertEquals(200, list.statusCode());
        assertTrue(list.body().contains("guncel"));

        HttpResponse<String> deleted = ApiSupport.send("DELETE", "/reviews/" + reviewId, null);
        assertEquals(204, deleted.statusCode());
        assertEquals(404, ApiSupport.send("GET", "/reviews/" + reviewId, null).statusCode());
        assertMovieRating(0.0, 0);
    }

    private String createMovie() throws Exception {
        HttpResponse<String> created = ApiSupport.send("POST", "/movies",
                "{\"title\":\"IT yorum " + UUID.randomUUID() + "\",\"director\":\"Nolan\",\"releaseYear\":1999}");
        assertEquals(201, created.statusCode());
        return ApiSupport.json(created.body()).getString("id");
    }

    private void assertMovieRating(double average, int count) throws Exception {
        JsonObject movie = ApiSupport.json(ApiSupport.send("GET", "/movies/" + movieId, null).body());
        assertEquals(average, movie.getJsonNumber("averageRating").doubleValue(), 0.001);
        assertEquals(count, movie.getInt("ratingCount"));
    }

    private static String reviewJson(String movie, int rating, String comment) {
        return "{\"userId\":\"" + USER_ID + "\",\"movieId\":\"" + movie + "\",\"rating\":" + rating
                + ",\"comment\":\"" + comment + "\"}";
    }
}
