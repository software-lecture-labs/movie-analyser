package com.movieanalyser.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.movieanalyser.config.SampleData.SeedMovie;
import com.movieanalyser.config.SampleData.SeedReview;
import com.movieanalyser.config.SampleData.SeedUser;
import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.Role;
import com.movieanalyser.entity.User;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SampleDataTest {

    private static final String ADMIN = "yonetici";

    @Test
    void hasOneAdminAndUniqueAccounts() {
        List<SeedUser> sampleUsers = SampleData.users(ADMIN);
        long admins = sampleUsers.stream().filter(user -> user.role() == Role.ADMIN).count();
        Set<String> usernames = new HashSet<>();
        Set<String> emails = new HashSet<>();

        assertEquals(1, admins);
        assertEquals(ADMIN, sampleUsers.get(0).username());
        assertEquals(ADMIN + "@movieanalyser.local", sampleUsers.get(0).email());
        assertEquals("baska", SampleData.users("baska").get(0).username());
        for (SeedUser user : sampleUsers) {
            assertTrue(usernames.add(user.username()));
            assertTrue(emails.add(user.email()));
            assertTrue(user.username().length() >= User.MIN_USERNAME_LENGTH);
        }
    }

    @Test
    void moviesUseAtMostThreeKnownGenres() {
        Set<String> titles = new HashSet<>();
        for (SeedMovie movie : SampleData.movies()) {
            assertTrue(titles.add(movie.title()));
            assertTrue(movie.genres().size() <= 3);
            assertTrue(movie.releaseYear() >= 1888);
            for (String genre : movie.genres()) {
                assertEquals(genre, Genre.fromCode(genre).code());
            }
        }
    }

    @Test
    void reviewsPointAtSeededUsersAndMovies() {
        Set<String> usernames = new HashSet<>();
        Set<String> titles = new HashSet<>();
        SampleData.users(ADMIN).forEach(user -> usernames.add(user.username()));
        SampleData.movies().forEach(movie -> titles.add(movie.title()));

        for (SeedReview review : SampleData.reviews()) {
            assertTrue(usernames.contains(review.username()));
            assertTrue(titles.contains(review.movieTitle()));
            assertTrue(review.rating() >= Review.MIN_RATING && review.rating() <= Review.MAX_RATING);
            assertTrue(review.comment() != null && review.comment().length() <= Review.MAX_COMMENT_LENGTH);
        }
    }
}
