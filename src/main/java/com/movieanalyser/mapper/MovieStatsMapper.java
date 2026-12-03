package com.movieanalyser.mapper;

import com.movieanalyser.dto.PopularMovieResponse;
import com.movieanalyser.dto.RatingCountResponse;
import com.movieanalyser.dto.RatingDistributionResponse;
import com.movieanalyser.service.PopularMovie;
import com.movieanalyser.service.RatingDistribution;

/**
 * Film istatistiklerini istemciye dönen DTO'lara çevirir.
 */
public final class MovieStatsMapper {

    private MovieStatsMapper() {
    }

    public static PopularMovieResponse toResponse(PopularMovie popular) {
        return new PopularMovieResponse(MovieMapper.toResponse(popular.movie()), popular.reviewCount());
    }

    public static RatingDistributionResponse toResponse(RatingDistribution distribution) {
        return new RatingDistributionResponse(
                distribution.movieId(),
                distribution.counts().stream().map(c -> new RatingCountResponse(c.rating(), c.count())).toList(),
                distribution.total());
    }
}
