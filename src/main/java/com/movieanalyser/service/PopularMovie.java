package com.movieanalyser.service;

import com.movieanalyser.entity.Movie;

/**
 * Popüler filmler listesindeki bir film ve seçilen dönemde aldığı yorum sayısı.
 */
public record PopularMovie(Movie movie, int reviewCount) {
}
