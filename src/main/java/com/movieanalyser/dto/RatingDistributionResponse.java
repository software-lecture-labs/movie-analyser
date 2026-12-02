package com.movieanalyser.dto;

import java.util.List;

/**
 * Bir filmin puan dağılımı; {@code counts} 1'den 10'a sıralı ve her zaman 10 elemanlıdır.
 */
public record RatingDistributionResponse(String movieId, List<RatingCountResponse> counts, int total) {
}
