package com.movieanalyser.service;

import java.util.List;

/**
 * Bir filmin puan dağılımı: 1'den 10'a her puan için yorum sayısı (hiç verilmemiş puanlar 0).
 *
 * @param movieId film id'si
 * @param counts  1'den 10'a sıralı, her zaman 10 eleman
 * @param total   toplam yorum sayısı
 */
public record RatingDistribution(String movieId, List<RatingCount> counts, int total) {
}
