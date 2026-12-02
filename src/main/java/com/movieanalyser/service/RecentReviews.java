package com.movieanalyser.service;

import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.User;
import jakarta.data.page.Page;
import java.util.Map;

/**
 * Son yorumların bir sayfası ve bu sayfadaki yorumların filmleri ile kullanıcıları (id'ye göre).
 * Silinmiş ya da bulunamayan bir film veya kullanıcı haritada yoktur.
 *
 * @param reviews yorumlar, en yeni önce
 * @param movies  sayfadaki yorumların filmleri
 * @param users   sayfadaki yorumların kullanıcıları
 */
public record RecentReviews(Page<Review> reviews, Map<String, Movie> movies, Map<String, User> users) {

    /** Yorumun filmi; bulunamadıysa {@code null}. */
    public Movie movieOf(Review review) {
        return movies.get(review.getMovieId());
    }

    /** Yorumu yazan kullanıcı; bulunamadıysa {@code null}. */
    public User userOf(Review review) {
        return users.get(review.getUserId());
    }
}
