package com.movieanalyser.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.config.SampleData.SeedUser;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.Role;
import com.movieanalyser.entity.User;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.ReviewRepository;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.PasswordHasher;
import com.movieanalyser.service.ReviewService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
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
    private static final String ADMIN_USERNAME = "yonetici";
    private static final String ADMIN_PASSWORD = "Deneme1234";

    @Mock
    private UserRepository users;

    @Mock
    private PasswordHasher hasher;

    @Mock
    private MovieService movies;

    @Mock
    private ReviewService reviews;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setUp() {
        lenient().when(users.findByUsername(anyString())).thenReturn(Optional.empty());
        lenient().when(movieRepository.findByTitleLower(anyString())).thenReturn(Optional.empty());
        lenient().when(reviewRepository.findByUserIdAndMovieId(nullable(String.class), nullable(String.class)))
                .thenReturn(Optional.empty());
    }

    @Test
    void doesNotWriteWhenDisabled() {
        seeder(false).seed();

        verifyNoInteractions(users, hasher, movies, reviews, movieRepository, reviewRepository);
    }

    @Test
    void doesNotWriteWhenPasswordOrUsernameMissing() {
        seeder(true, ADMIN_USERNAME, "").seed();
        seeder(true, ADMIN_USERNAME, "   ").seed();
        seeder(true, ADMIN_USERNAME, null).seed();
        seeder(true, "", ADMIN_PASSWORD).seed();
        seeder(true, "  ", ADMIN_PASSWORD).seed();

        verifyNoInteractions(users, hasher, movies, reviews, movieRepository, reviewRepository);
    }

    @Test
    void doesNotWriteWhenPasswordTooShort() {
        seeder(true, ADMIN_USERNAME, "kisa").seed();

        verifyNoInteractions(users, hasher, movies, reviews, movieRepository, reviewRepository);
    }

    @Test
    void doesNotWriteWhenAdminUsernameCollides() {
        seeder(true, "seyma", ADMIN_PASSWORD).seed();
        seeder(true, "ELA", ADMIN_PASSWORD).seed();

        verifyNoInteractions(users, hasher, movies, reviews, movieRepository, reviewRepository);
    }

    @Test
    void doesNotWriteWhenMarkerUserAlreadyExists() {
        when(users.findByUsername(ADMIN_USERNAME)).thenReturn(Optional.of(
                User.create(ADMIN_USERNAME, ADMIN_USERNAME + "@movieanalyser.local", "hash", NOW, Role.ADMIN)));

        seeder(true).seed();

        verify(users, never()).save(any());
        verifyNoInteractions(hasher, movies, reviews, movieRepository, reviewRepository);
    }

    @Test
    void writesHashedUsersMoviesAndReviewsWhenEmpty() {
        when(hasher.hash(ADMIN_PASSWORD)).thenReturn("hashed-password");
        List<String> steps = new ArrayList<>();
        when(users.save(any(User.class))).thenAnswer(call -> {
            User user = call.getArgument(0);
            steps.add(user.getUsername());
            return user;
        });
        when(movies.addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any()))
                .thenAnswer(call -> {
                    steps.add("movie");
                    return Movie.create(call.getArgument(0), call.getArgument(1),
                            call.getArgument(2), call.getArgument(3), null);
                });
        when(reviews.addReview(nullable(String.class), nullable(String.class), anyInt(), anyString()))
                .thenAnswer(call -> {
                    steps.add("review");
                    return null;
                });

        seeder(true).seed();

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users, times(SampleData.users(ADMIN_USERNAME).size())).save(saved.capture());
        assertEquals(expectedUserOrder(), saved.getAllValues().stream().map(User::getUsername).toList());
        assertEquals(1, saved.getAllValues().stream().filter(user -> user.getRole() == Role.ADMIN).count());
        assertTrue(saved.getAllValues().stream().allMatch(user -> "hashed-password".equals(user.getPasswordHash())));
        assertFalse(saved.getAllValues().stream().anyMatch(user ->
                ADMIN_PASSWORD.equals(user.getPasswordHash())));
        verify(movies, times(SampleData.movies().size()))
                .addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any());
        verify(reviews, times(SampleData.reviews().size()))
                .addReview(nullable(String.class), nullable(String.class), anyInt(), anyString());
        int markerAt = steps.lastIndexOf(ADMIN_USERNAME);
        assertEquals(steps.size() - 1, markerAt);
        assertTrue(markerAt > steps.lastIndexOf("movie"));
        assertTrue(markerAt > steps.lastIndexOf("review"));
    }

    @Test
    void skipsRowsAlreadyStoredAndStillSavesMarkerLast() {
        User seyma = User.create("seyma", "seyma@movieanalyser.local", "hash", NOW, Role.USER);
        when(users.findByUsername(anyString())).thenAnswer(call ->
                "seyma".equals(call.getArgument(0)) ? Optional.of(seyma) : Optional.empty());
        when(movieRepository.findByTitleLower(anyString())).thenAnswer(call ->
                "inception".equals(call.getArgument(0))
                        ? Optional.of(Movie.create("Inception", "Christopher Nolan", 2010, "x", null))
                        : Optional.empty());
        when(reviewRepository.findByUserIdAndMovieId(nullable(String.class), nullable(String.class)))
                .thenReturn(Optional.of(Review.create("user-1", "movie-1", 8, "var", NOW)));
        when(hasher.hash(ADMIN_PASSWORD)).thenReturn("hashed-password");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(movies.addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any()))
                .thenAnswer(call -> Movie.create(call.getArgument(0), call.getArgument(1),
                        call.getArgument(2), call.getArgument(3), null));

        seeder(true).seed();

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users, times(2)).save(saved.capture());
        assertEquals(List.of("ela", ADMIN_USERNAME),
                saved.getAllValues().stream().map(User::getUsername).toList());
        verify(movies, never()).addMovie(eq("Inception"), anyString(), anyInt(), anyString(),
                nullable(String.class), any());
        verify(movies, times(SampleData.movies().size() - 1))
                .addMovie(anyString(), anyString(), anyInt(), anyString(), nullable(String.class), any());
        verify(reviews, never()).addReview(any(), any(), anyInt(), any());
    }

    private DatabaseSeeder seeder(boolean enabled) {
        return seeder(enabled, ADMIN_USERNAME, ADMIN_PASSWORD);
    }

    private DatabaseSeeder seeder(boolean enabled, String username, String password) {
        return new DatabaseSeeder(users, hasher, Clock.fixed(NOW, ZoneOffset.UTC), movies, reviews,
                movieRepository, reviewRepository, enabled,
                Optional.ofNullable(username), Optional.ofNullable(password));
    }

    private static List<String> expectedUserOrder() {
        List<String> names = new ArrayList<>();
        for (SeedUser sample : SampleData.users(ADMIN_USERNAME)) {
            if (!ADMIN_USERNAME.equals(sample.username())) {
                names.add(sample.username());
            }
        }
        names.add(ADMIN_USERNAME);
        return names;
    }
}
