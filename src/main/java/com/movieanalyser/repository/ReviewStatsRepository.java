package com.movieanalyser.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;

/**
 * Yorumlardan hesaplanan istatistikler. Eşleme katmanının türetilmiş sorguları gruplama
 * yapamadığı için MongoDB aggregation sorguları sürücüyle doğrudan çalıştırılır.
 *
 * <p>Zaman aralığı filtresi {@code ix_reviews_created}, film filtresi
 * {@code ix_reviews_movie_created} index'ini kullanır.</p>
 */
@ApplicationScoped
public class ReviewStatsRepository {

    private static final String COUNT = "count";

    private MongoCollection<Document> reviews;

    @Inject
    public ReviewStatsRepository(MongoDatabase database) {
        this.reviews = database.getCollection("reviews");
    }

    /** Application scope'lu bu bean için proxy oluşturabilmesi adına CDI tarafından gereklidir. */
    protected ReviewStatsRepository() {
        // doğrudan kullanılmaz
    }

    /**
     * Verilen andan sonra yazılan yorumlara göre en çok yorum alan filmler, çoktan aza;
     * eşitlikte film id'sine göre (sıra her seferinde aynı olsun diye).
     */
    public List<MovieReviewCount> mostReviewedSince(Instant since, int limit) {
        List<MovieReviewCount> result = new ArrayList<>();
        reviews.aggregate(List.of(
                        Aggregates.match(Filters.gte("createdAt", Date.from(since))),
                        Aggregates.group("$movieId", Accumulators.sum(COUNT, 1)),
                        Aggregates.sort(Sorts.orderBy(Sorts.descending(COUNT), Sorts.ascending("_id"))),
                        Aggregates.limit(limit)))
                .forEach(doc -> result.add(new MovieReviewCount(doc.getString("_id"), doc.getInteger(COUNT))));
        return result;
    }

    /** Bir filmin her puanı için yorum sayısı; hiç verilmemiş puanlar haritada yoktur. */
    public Map<Integer, Integer> ratingCounts(String movieId) {
        Map<Integer, Integer> result = new HashMap<>();
        reviews.aggregate(List.of(
                        Aggregates.match(Filters.eq("movieId", movieId)),
                        Aggregates.group("$rating", Accumulators.sum(COUNT, 1))))
                .forEach(doc -> result.put(doc.getInteger("_id"), doc.getInteger(COUNT)));
        return result;
    }
}
