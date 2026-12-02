package com.movieanalyser.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.movieanalyser.support.MongoTestSupport;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Yorum istatistikleri gerçek MongoDB'deki aggregation sorgularıyla hesaplanır.
 * Her test kendi film id'leriyle çalışır ve sonunda yalnızca kendi kayıtlarını siler.
 */
class ReviewStatsRepositoryIT {

    private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");

    private static MongoClient client;
    private static MongoDatabase database;

    private ReviewStatsRepository repository;
    private MongoCollection<Document> reviews;
    private final String movieA = new ObjectId().toHexString();
    private final String movieB = new ObjectId().toHexString();
    private final String movieC = new ObjectId().toHexString();

    @BeforeAll
    static void connect() {
        client = MongoTestSupport.client();
        database = MongoTestSupport.database(client);
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void setUp() {
        repository = new ReviewStatsRepository(database);
        reviews = database.getCollection("reviews");
    }

    @AfterEach
    void removeTestData() {
        reviews.deleteMany(Filters.in("movieId", movieA, movieB, movieC));
    }

    @Test
    void mostReviewedSinceCountsOnlyRecentReviewsMostFirst() {
        insert(movieA, 8, NOW.minus(1, ChronoUnit.DAYS));
        insert(movieA, 9, NOW.minus(2, ChronoUnit.DAYS));
        insert(movieB, 7, NOW.minus(3, ChronoUnit.DAYS));
        insert(movieB, 6, NOW.minus(4, ChronoUnit.DAYS));
        insert(movieB, 5, NOW.minus(5, ChronoUnit.DAYS));
        // Pencerenin dışında: sayılmaz
        insert(movieC, 10, NOW.minus(30, ChronoUnit.DAYS));
        insert(movieC, 10, NOW.minus(31, ChronoUnit.DAYS));
        insert(movieC, 10, NOW.minus(32, ChronoUnit.DAYS));
        insert(movieC, 10, NOW.minus(33, ChronoUnit.DAYS));

        List<MovieReviewCount> result = mine(repository.mostReviewedSince(NOW.minus(7, ChronoUnit.DAYS), 100));

        assertEquals(List.of(new MovieReviewCount(movieB, 3), new MovieReviewCount(movieA, 2)), result);
    }

    @Test
    void mostReviewedSinceRespectsLimit() {
        insert(movieA, 8, NOW);

        assertEquals(1, repository.mostReviewedSince(NOW.minus(1, ChronoUnit.DAYS), 1).size());
    }

    @Test
    void ratingCountsGroupsByRatingForOneMovie() {
        insert(movieA, 10, NOW);
        insert(movieA, 10, NOW);
        insert(movieA, 3, NOW);
        insert(movieB, 3, NOW);

        assertEquals(Map.of(10, 2, 3, 1), repository.ratingCounts(movieA));
    }

    @Test
    void ratingCountsOfMovieWithoutReviewsIsEmpty() {
        assertTrue(repository.ratingCounts(movieC).isEmpty());
    }

    /** Test veritabanında başka testlerin kayıtları olabilir; yalnızca bu testin filmleri karşılaştırılır. */
    private List<MovieReviewCount> mine(List<MovieReviewCount> all) {
        return all.stream().filter(c -> List.of(movieA, movieB, movieC).contains(c.movieId())).toList();
    }

    private void insert(String movieId, int rating, Instant createdAt) {
        reviews.insertOne(new Document("_id", new ObjectId())
                .append("rating", rating)
                .append("userId", new ObjectId().toHexString())
                .append("movieId", movieId)
                .append("createdAt", Date.from(createdAt))
                .append("updatedAt", Date.from(createdAt)));
    }
}
