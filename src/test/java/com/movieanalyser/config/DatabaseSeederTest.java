package com.movieanalyser.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Role;
import com.movieanalyser.entity.User;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.PasswordHasher;
import com.movieanalyser.service.ReviewService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DatabaseSeederTest {

    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");

    @Mock
    private UserRepository users;

    @Mock
    private PasswordHasher hasher;

    @Mock
    private MovieService movies;

    @Mock
    private ReviewService reviews;

    private DatabaseSeeder seeder;

    @BeforeEach
    void setUp() {
        seeder = new DatabaseSeeder(users, hasher, Clock.fixed(NOW, ZoneOffset.UTC), movies, reviews);
    }

    @Test
    void doesNotWriteWhenDisabled() {
        seeder.seed(false);

        verifyNoInteractions(users, hasher, movies, reviews);
    }

    @Test
    void doesNotWriteWhenMarkerUserAlreadyExists() {
        when(users.findByUsername(SampleData.MARKER_USERNAME)).thenReturn(Optional.of(
                User.create(SampleData.MARKER_USERNAME, "admin@movieanalyser.local", "hash", NOW, Role.ADMIN)));

        seeder.seed(true);

        verify(users, never()).save(any());
        verifyNoInteractions(hasher, movies, reviews);
    }

    @Test
    void writesHashedUsersMoviesAndReviewsWhenEmpty() {
        when(users.findByUsername(SampleData.MARKER_USERNAME)).thenReturn(Optional.empty());
        when(hasher.hash(SampleData.PASSWORD)).thenReturn("hashed-password");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(movies.addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any()))
                .thenAnswer(call -> Movie.create(call.getArgument(0), call.getArgument(1),
                        call.getArgument(2), call.getArgument(3), null));

        seeder.seed(true);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users, times(SampleData.users().size())).save(saved.capture());
        assertEquals(1, saved.getAllValues().stream().filter(user -> user.getRole() == Role.ADMIN).count());
        assertTrue(saved.getAllValues().stream().allMatch(user -> "hashed-password".equals(user.getPasswordHash())));
        assertFalse(saved.getAllValues().stream().anyMatch(user ->
                SampleData.PASSWORD.equals(user.getPasswordHash())));
        verify(movies, times(SampleData.movies().size()))
                .addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any());
        verify(reviews, times(SampleData.reviews().size()))
                .addReview(nullable(String.class), nullable(String.class), anyInt(), anyString());
    }

    @Test
    void systemPropertyTurnsSeedingOnAndOff() {
        System.setProperty("seed.on-start", "true");
        try {
            assertTrue(DatabaseSeeder.isEnabled());
            System.setProperty("seed.on-start", "false");
            assertFalse(DatabaseSeeder.isEnabled());
        } finally {
            System.clearProperty("seed.on-start");
        }
    }
}
