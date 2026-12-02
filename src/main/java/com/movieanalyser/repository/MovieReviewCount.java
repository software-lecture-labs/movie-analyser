package com.movieanalyser.repository;

/**
 * Bir filmin belirli bir zaman aralığındaki yorum sayısı.
 *
 * @param movieId film id'si
 * @param count   yorum sayısı
 */
public record MovieReviewCount(String movieId, int count) {
}
