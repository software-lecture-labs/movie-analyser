package com.movieanalyser.service;

/**
 * Sitedeki yorum akışı: tüm filmlerdeki en yeni yorumlar, film ve kullanıcı bilgisiyle.
 */
public interface ReviewFeedService {

    /**
     * En yeni yorumlar, sayfa sayfa; her yorumun filmi ve kullanıcısı da döner.
     *
     * @throws com.movieanalyser.exception.BusinessRuleException sayfa bilgisi geçersizse
     */
    RecentReviews listRecent(int page, int size);
}
