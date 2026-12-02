package com.movieanalyser.mapper;

import com.movieanalyser.dto.RecentReviewResponse;
import com.movieanalyser.dto.ReviewMovieResponse;
import com.movieanalyser.dto.ReviewUserResponse;
import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.User;
import java.util.List;

/**
 * Akıştaki yorumu, filmi ve kullanıcısıyla birlikte DTO'ya çevirir.
 */
public final class RecentReviewMapper {

    private RecentReviewMapper() {
    }

    /**
     * @param movie yorumun filmi; {@code null} ise özet yalnızca film id'sini taşır
     * @param user  yorumu yazan; {@code null} ise özet yalnızca kullanıcı id'sini taşır
     */
    public static RecentReviewResponse toResponse(Review review, Movie movie, User user) {
        return new RecentReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                movieSummary(review.getMovieId(), movie),
                new ReviewUserResponse(review.getUserId(), user == null ? null : user.getUsername()));
    }

    private static ReviewMovieResponse movieSummary(String movieId, Movie movie) {
        if (movie == null) {
            return new ReviewMovieResponse(movieId, null, null, null, List.of());
        }
        return new ReviewMovieResponse(movieId, movie.getTitle(), movie.getReleaseYear(), movie.getPosterUrl(),
                movie.getGenres().stream().map(Genre::code).toList());
    }
}
