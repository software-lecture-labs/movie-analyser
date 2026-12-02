package com.movieanalyser.controller;

import com.movieanalyser.dto.RatingDistributionResponse;
import com.movieanalyser.mapper.MovieStatsMapper;
import com.movieanalyser.service.MovieStatsService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Bir filmin puan dağılımı: {@code GET /api/movies/{movieId}/rating-distribution}.
 */
@Path("/movies/{movieId}/rating-distribution")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class RatingDistributionResource {

    private MovieStatsService stats;

    @Inject
    public RatingDistributionResource(MovieStatsService stats) {
        this.stats = stats;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected RatingDistributionResource() {
        // doğrudan kullanılmaz
    }

    /** Film yoksa 404 (kural serviste). */
    @GET
    public RatingDistributionResponse get(@PathParam("movieId") String movieId) {
        return MovieStatsMapper.toResponse(stats.ratingDistribution(movieId));
    }
}
