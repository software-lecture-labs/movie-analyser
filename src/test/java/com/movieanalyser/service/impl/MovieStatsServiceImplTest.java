package com.movieanalyser.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.entity.Movie;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.exception.ResourceNotFoundException;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.MovieReviewCount;
import com.movieanalyser.repository.ReviewStatsRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.PopularMovie;
import com.movieanalyser.service.RatingDistribution;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovieStatsServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
    private static final String MOVIE_A = "6b060c259c09bf675bb8c53f";
    private static final String MOVIE_B = "6b060c259c09bf675bb8c540";

    @Mock
    private ReviewStatsRepository stats;

    @Mock
    private MovieRepository movies;

    @Mock
    private MovieService movieService;

    private MovieStatsServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MovieStatsServiceImpl(stats, movies, movieService, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void popularMoviesCountReviewsInTheLastDaysAndSkipDeletedMovies() {
        Movie parazit = Movie.create("Parazit", "Bong Joon-ho", 2019, null, null);
        when(stats.mostReviewedSince(Instant.parse("2026-11-22T10:00:00Z"), 10))
                .thenReturn(List.of(new MovieReviewCount(MOVIE_A, 5), new MovieReviewCount(MOVIE_B, 2)));
        when(movies.findById(MOVIE_A)).thenReturn(Optional.of(parazit));
        // Yorumları duran ama silinmiş bir film listede görünmez
        when(movies.findById(MOVIE_B)).thenReturn(Optional.empty());

        List<PopularMovie> result = service.popularMovies(7, 10);

        assertEquals(1, result.size());
        assertSame(parazit, result.get(0).movie());
        assertEquals(5, result.get(0).reviewCount());
    }

    @Test
    void popularMoviesRejectsOutOfRangeValuesWithoutQuerying() {
        assertThrows(BusinessRuleException.class, () -> service.popularMovies(0, 10));
        assertThrows(BusinessRuleException.class, () -> service.popularMovies(366, 10));
        assertThrows(BusinessRuleException.class, () -> service.popularMovies(7, 0));
        assertThrows(BusinessRuleException.class, () -> service.popularMovies(7, 51));

        verifyNoInteractions(stats, movies);
    }

    @Test
    void popularMoviesAcceptsBoundaryValues() {
        when(stats.mostReviewedSince(Instant.parse("2026-11-28T10:00:00Z"), 50)).thenReturn(List.of());
        when(stats.mostReviewedSince(Instant.parse("2025-11-29T10:00:00Z"), 1)).thenReturn(List.of());

        assertEquals(List.of(), service.popularMovies(1, 50));
        assertEquals(List.of(), service.popularMovies(365, 1));
    }

    @Test
    void ratingDistributionListsEveryRatingFromOneToTen() {
        when(stats.ratingCounts(MOVIE_A)).thenReturn(Map.of(10, 4, 7, 2, 1, 1));

        RatingDistribution result = service.ratingDistribution(MOVIE_A);

        verify(movieService).getMovie(MOVIE_A);
        assertEquals(MOVIE_A, result.movieId());
        assertEquals(10, result.counts().size());
        assertEquals(1, result.counts().get(0).rating());
        assertEquals(1, result.counts().get(0).count());
        assertEquals(0, result.counts().get(4).count());
        assertEquals(2, result.counts().get(6).count());
        assertEquals(10, result.counts().get(9).rating());
        assertEquals(4, result.counts().get(9).count());
        assertEquals(7, result.total());
    }

    @Test
    void ratingDistributionOfMissingMovieIsNotFound() {
        when(movieService.getMovie(MOVIE_A)).thenThrow(new ResourceNotFoundException("Film bulunamadı"));

        assertThrows(ResourceNotFoundException.class, () -> service.ratingDistribution(MOVIE_A));
        verifyNoInteractions(stats);
    }
}
