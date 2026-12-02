package com.movieanalyser.dto;

/**
 * Popüler filmler listesindeki bir film ve seçilen dönemde aldığı yorum sayısı.
 */
public record PopularMovieResponse(MovieResponse movie, int reviewCount) {
}
