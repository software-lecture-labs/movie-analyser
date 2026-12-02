package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.dto.PopularMovieResponse;
import com.movieanalyser.dto.RatingDistributionResponse;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.service.MovieStatsService;
import com.movieanalyser.service.PopularMovie;
import com.movieanalyser.service.RatingCount;
import com.movieanalyser.service.RatingDistribution;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovieStatsResourcesTest {

    private static final String MOVIE_ID = "6b060c259c09bf675bb8c53f";

    @Mock
    private MovieStatsService stats;

    @Test
    void popularUsesDefaultsOfSevenDaysAndTenMovies() {
        when(stats.popularMovies(7, 10)).thenReturn(
                List.of(new PopularMovie(Movie.create("Parazit", "Bong Joon-ho", 2019, null, null), 5)));

        List<PopularMovieResponse> response = new PopularMoviesResource(stats).list(null, null);

        assertEquals(1, response.size());
        assertEquals("Parazit", response.get(0).movie().title());
        assertEquals(5, response.get(0).reviewCount());
    }

    @Test
    void popularPassesRequestedValues() {
        when(stats.popularMovies(30, 5)).thenReturn(List.of());

        assertEquals(List.of(), new PopularMoviesResource(stats).list("30", "5"));
    }

    @Test
    void popularWithNonNumericDaysIs400() {
        assertThrows(BusinessRuleException.class, () -> new PopularMoviesResource(stats).list("hafta", null));
        verifyNoInteractions(stats);
    }

    @Test
    void ratingDistributionIsReturnedAsOrderedList() {
        List<RatingCount> counts = IntStream.rangeClosed(1, 10)
                .mapToObj(r -> new RatingCount(r, r == 10 ? 3 : 0)).toList();
        when(stats.ratingDistribution(MOVIE_ID)).thenReturn(new RatingDistribution(MOVIE_ID, counts, 3));

        RatingDistributionResponse response = new RatingDistributionResource(stats).get(MOVIE_ID);

        assertEquals(MOVIE_ID, response.movieId());
        assertEquals(3, response.total());
        assertEquals(10, response.counts().size());
        assertEquals(10, response.counts().get(9).rating());
        assertEquals(3, response.counts().get(9).count());
    }
}
