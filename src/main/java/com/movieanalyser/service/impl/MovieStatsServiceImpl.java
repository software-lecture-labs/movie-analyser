package com.movieanalyser.service.impl;

import com.movieanalyser.entity.Review;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.ReviewStatsRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.MovieStatsService;
import com.movieanalyser.service.PopularMovie;
import com.movieanalyser.service.RatingCount;
import com.movieanalyser.service.RatingDistribution;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Popüler filmleri ve puan dağılımını {@link ReviewStatsRepository}'nin aggregation sonuçlarından üretir.
 */
@ApplicationScoped
public class MovieStatsServiceImpl implements MovieStatsService {

    static final int MAX_DAYS = 365;
    static final int MAX_POPULAR = 50;

    private ReviewStatsRepository stats;
    private MovieRepository movies;
    private MovieService movieService;
    private Clock clock;

    @Inject
    public MovieStatsServiceImpl(ReviewStatsRepository stats, MovieRepository movies, MovieService movieService,
                                 Clock clock) {
        this.stats = stats;
        this.movies = movies;
        this.movieService = movieService;
        this.clock = clock;
    }

    /** CDI'nin bu application scoped bean için proxy oluşturabilmesi için gerekli. */
    protected MovieStatsServiceImpl() {
        // doğrudan kullanılmaz
    }

    @Override
    public List<PopularMovie> popularMovies(int days, int size) {
        requireRange(days, "days", MAX_DAYS);
        requireRange(size, "size", MAX_POPULAR);
        return stats.mostReviewedSince(clock.instant().minus(days, ChronoUnit.DAYS), size).stream()
                // Yorumları kalmış ama silinmiş bir film listede gösterilmez
                .map(count -> movies.findById(count.movieId())
                        .map(movie -> new PopularMovie(movie, count.count())))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public RatingDistribution ratingDistribution(String movieId) {
        // Olmayan film için boş dağılım değil 404 dönsün
        movieService.getMovie(movieId);
        Map<Integer, Integer> counts = stats.ratingCounts(movieId);
        List<RatingCount> all = IntStream.rangeClosed(Review.MIN_RATING, Review.MAX_RATING)
                .mapToObj(rating -> new RatingCount(rating, counts.getOrDefault(rating, 0)))
                .toList();
        return new RatingDistribution(movieId, all, all.stream().mapToInt(RatingCount::count).sum());
    }

    private static void requireRange(int value, String name, int max) {
        if (value < 1 || value > max) {
            throw new BusinessRuleException(name + " 1 ile " + max + " arasında olmalı, gelen: " + value);
        }
    }
}
