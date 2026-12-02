package com.movieanalyser.service.impl;

import com.movieanalyser.entity.Review;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.ReviewRepository;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.RecentReviews;
import com.movieanalyser.service.ReviewFeedService;
import jakarta.data.Order;
import jakarta.data.Sort;
import jakarta.data.page.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Son yorumları okur; sayfadaki her farklı film ve kullanıcı yalnızca bir kez okunur
 * (sayfa en fazla {@link Paging#MAX_SIZE} yorum olduğu için okuma sayısı sınırlıdır).
 */
@ApplicationScoped
public class ReviewFeedServiceImpl implements ReviewFeedService {

    // En yeni önce, aynı anda yazılanlarda id ile sabit sıra; index MongoIndexes'te (ix_reviews_created)
    private static final Order<Review> NEWEST_FIRST = Order.by(Sort.desc("createdAt"), Sort.desc("id"));

    private ReviewRepository reviews;
    private MovieRepository movies;
    private UserRepository users;

    @Inject
    public ReviewFeedServiceImpl(ReviewRepository reviews, MovieRepository movies, UserRepository users) {
        this.reviews = reviews;
        this.movies = movies;
        this.users = users;
    }

    /** CDI'nin bu application scoped bean için proxy oluşturabilmesi için gerekli. */
    protected ReviewFeedServiceImpl() {
        // doğrudan kullanılmaz
    }

    @Override
    public RecentReviews listRecent(int page, int size) {
        Page<Review> result = reviews.findAll(Paging.of(page, size), NEWEST_FIRST);
        return new RecentReviews(result,
                byId(result, Review::getMovieId, movies::findById),
                byId(result, Review::getUserId, users::findById));
    }

    /** Sayfadaki tekrarsız id'leri okuyup bulunanları id'ye göre döndürür. */
    private static <T> Map<String, T> byId(Page<Review> page, Function<Review, String> idOf,
                                           Function<String, Optional<T>> find) {
        return page.content().stream()
                .map(idOf)
                .distinct()
                .map(id -> find.apply(id).map(found -> Map.entry(id, found)))
                .flatMap(Optional::stream)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
