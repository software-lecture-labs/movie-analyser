package com.movieanalyser.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.movieanalyser.dto.RecentReviewResponse;
import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.User;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecentReviewMapperTest {

    private static final String MOVIE_ID = "6b060c259c09bf675bb8c53f";
    private static final String USER_ID = "6b060c259c09bf675bb8c53e";
    private static final Instant NOW = Instant.parse("2026-11-28T10:00:00Z");

    private final Review review = Review.create(USER_ID, MOVIE_ID, 9, "Final çok sert.", NOW);

    @Test
    void includesMovieAndUserSummaries() {
        Movie movie = Movie.create("Parazit", "Bong Joon-ho", 2019, null, "https://x/p.jpg", List.of(Genre.DRAMA));
        User user = User.create("ela", "ela@ornek.com", "hash", NOW);

        RecentReviewResponse response = RecentReviewMapper.toResponse(review, movie, user);

        assertEquals(9, response.rating());
        assertEquals("Final çok sert.", response.comment());
        assertEquals(NOW, response.createdAt());
        assertEquals(MOVIE_ID, response.movie().id());
        assertEquals("Parazit", response.movie().title());
        assertEquals(2019, response.movie().releaseYear());
        assertEquals("https://x/p.jpg", response.movie().posterUrl());
        assertEquals(List.of("drama"), response.movie().genres());
        assertEquals(USER_ID, response.user().id());
        assertEquals("ela", response.user().username());
    }

    @Test
    void missingMovieOrUserKeepsOnlyTheirIds() {
        RecentReviewResponse response = RecentReviewMapper.toResponse(review, null, null);

        assertEquals(MOVIE_ID, response.movie().id());
        assertNull(response.movie().title());
        assertEquals(List.of(), response.movie().genres());
        assertEquals(USER_ID, response.user().id());
        assertNull(response.user().username());
    }
}
