package com.movieanalyser.service;

import java.util.List;

/**
 * Yorumlardan hesaplanan film istatistikleri: popüler filmler ve puan dağılımı.
 */
public interface MovieStatsService {

    /**
     * Son {@code days} günde en çok yorum alan filmler, çoktan aza.
     *
     * @throws com.movieanalyser.exception.BusinessRuleException {@code days} 1-365 ya da {@code size} 1-50 dışındaysa
     */
    List<PopularMovie> popularMovies(int days, int size);

    /**
     * Bir filmin 1-10 puan dağılımı.
     *
     * @throws com.movieanalyser.exception.ResourceNotFoundException id bozuksa ya da film yoksa
     */
    RatingDistribution ratingDistribution(String movieId);
}
