package com.movieanalyser.controller;

import com.movieanalyser.dto.PopularMovieResponse;
import com.movieanalyser.mapper.MovieStatsMapper;
import com.movieanalyser.service.MovieStatsService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

/**
 * Popüler filmler: {@code GET /api/movies/popular}. Sabit yol olduğu için {@code /movies/{id}} yolundan önce eşleşir.
 */
@Path("/movies/popular")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class PopularMoviesResource {

    static final int DEFAULT_DAYS = 7;
    static final int DEFAULT_SIZE = 10;

    private MovieStatsService stats;

    @Inject
    public PopularMoviesResource(MovieStatsService stats) {
        this.stats = stats;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected PopularMoviesResource() {
        // doğrudan kullanılmaz
    }

    /** {@code ?days=} varsayılan 7 (1-365), {@code ?size=} varsayılan 10 (1-50); en çok yorum alan önce. */
    @GET
    public List<PopularMovieResponse> list(@QueryParam("days") String days, @QueryParam("size") String size) {
        return stats.popularMovies(QueryParams.toInt(days, "days", DEFAULT_DAYS),
                        QueryParams.toInt(size, "size", DEFAULT_SIZE)).stream()
                .map(MovieStatsMapper::toResponse)
                .toList();
    }
}
