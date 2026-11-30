package com.movieanalyser.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.movieanalyser.config.MongoIndexes;
import com.movieanalyser.entity.Review;
import com.movieanalyser.exception.ConflictException;
import com.movieanalyser.support.MongoTestSupport;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Aynı filme aynı anda yapılan yorum yazmalarının hiçbir güncellemeyi kaybetmediğini gösterir.
 * Her yazma kendi MongoDB transaction'ında çalışır; aynı film belgesine yazan transaction'lar
 * çakışınca sürücü kaybedeni yeniden dener.
 */
class ReviewConcurrencyIT {

    private static final double DELTA = 1e-9;
    private static final int THREADS = 10;
    private static final Instant NOW = Instant.parse("2026-11-28T10:00:00Z");
    private static final Instant LATER = Instant.parse("2026-11-28T11:00:00Z");

    private static MongoClient client;
    private static MongoDatabase database;

    private ReviewTransactionRepository repository;
    private MongoCollection<Document> reviews;
    private MongoCollection<Document> movies;
    private ObjectId movieId;

    @BeforeAll
    static void connect() {
        client = MongoTestSupport.client();
        database = MongoTestSupport.database(client);
        // Aynı kullanıcının ikinci yorumunu reddeden benzersiz indeks burada oluşturulur
        MongoIndexes.definitions().forEach((name, indexes) -> database.getCollection(name).createIndexes(indexes));
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void createMovie() {
        repository = new ReviewTransactionRepository(client, database);
        reviews = database.getCollection("reviews");
        movies = database.getCollection("movies");
        movieId = new ObjectId();
        movies.insertOne(new Document("_id", movieId).append("title", "Concurrency movie")
                .append("averageRating", 0.0).append("ratingCount", 0));
    }

    @AfterEach
    void removeTestData() {
        reviews.deleteMany(byMovie());
        movies.deleteOne(Filters.eq("_id", movieId));
    }

    @Test
    void concurrentDuplicateAddsKeepOneReview() throws InterruptedException {
        String userId = new ObjectId().toHexString();
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            Review review = review(userId, 7);
            tasks.add(() -> repository.add(review));
        }

        int succeeded = 0;
        int conflicts = 0;
        for (Future<String> result : runAll(tasks)) {
            try {
                assertNotNull(result.get());
                succeeded++;
            } catch (ExecutionException e) {
                assertInstanceOf(ConflictException.class, e.getCause());
                conflicts++;
            }
        }

        assertEquals(1, succeeded);
        assertEquals(THREADS - 1, conflicts);
        assertEquals(1, reviews.countDocuments(byMovie()));
        assertMovie(7.0, 1);
    }

    @Test
    void concurrentUpdatesLoseNoChange() throws Exception {
        List<String> ids = addReviews(1, 1, 1, 1, 1, 1, 1, 1, 1, 1);

        List<Callable<Void>> tasks = new ArrayList<>();
        for (String id : ids) {
            tasks.add(() -> {
                repository.update(id, 10, "güncellendi", LATER);
                return null;
            });
        }
        waitForAll(runAll(tasks));

        assertMovie(10.0, THREADS);
    }

    @Test
    void concurrentDeletesResetMovie() throws Exception {
        List<String> ids = addReviews(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        List<Callable<Void>> tasks = new ArrayList<>();
        for (String id : ids) {
            tasks.add(() -> {
                repository.delete(id);
                return null;
            });
        }
        waitForAll(runAll(tasks));

        assertEquals(0, reviews.countDocuments(byMovie()));
        assertMovie(0.0, 0);
    }

    @Test
    void mixedConcurrentWritesMatchStoredReviews() throws Exception {
        List<String> ids = addReviews(2, 4, 6, 8, 10);

        List<Callable<Void>> tasks = new ArrayList<>();
        // İlk üç yorum 1'e güncellenir, son ikisi silinir, beş yeni yorum eklenir
        for (String id : ids.subList(0, 3)) {
            tasks.add(() -> {
                repository.update(id, 1, null, LATER);
                return null;
            });
        }
        for (String id : ids.subList(3, 5)) {
            tasks.add(() -> {
                repository.delete(id);
                return null;
            });
        }
        for (int rating = 1; rating <= 5; rating++) {
            Review review = review(new ObjectId().toHexString(), rating);
            tasks.add(() -> {
                repository.add(review);
                return null;
            });
        }
        waitForAll(runAll(tasks));

        // Kalan puanlar: 1, 1, 1 ve 1, 2, 3, 4, 5; toplam 18, sayı 8
        assertMovie(18.0 / 8, 8);
        assertMovieMatchesStoredReviews();
    }

    private List<String> addReviews(int... ratings) {
        List<String> ids = new ArrayList<>();
        for (int rating : ratings) {
            ids.add(repository.add(review(new ObjectId().toHexString(), rating)));
        }
        return ids;
    }

    private Review review(String userId, int rating) {
        return Review.create(userId, movieId.toHexString(), rating, "yorum " + rating, NOW);
    }

    /** Görevlerin hepsini aynı anda başlatır ve bitmelerini bekler. */
    private static <T> List<Future<T>> runAll(List<Callable<T>> tasks) throws InterruptedException {
        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            return pool.invokeAll(tasks);
        }
    }

    /** Görevlerden biri hata verdiyse testi o hatayla düşürür. */
    private static <T> void waitForAll(List<Future<T>> results) throws ExecutionException, InterruptedException {
        for (Future<T> result : results) {
            result.get();
        }
    }

    private Bson byMovie() {
        return Filters.eq("movieId", movieId.toHexString());
    }

    private void assertMovie(double expectedAverage, int expectedCount) {
        Document movie = movies.find(Filters.eq("_id", movieId)).first();
        assertNotNull(movie);
        assertEquals(expectedAverage, ((Number) movie.get("averageRating")).doubleValue(), DELTA);
        assertEquals(expectedCount, ((Number) movie.get("ratingCount")).intValue());
    }

    /** Film özeti, koleksiyonda gerçekten kalan yorumlardan hesaplananla aynı olmalı. */
    private void assertMovieMatchesStoredReviews() {
        int count = 0;
        int total = 0;
        for (Document review : reviews.find(byMovie())) {
            total += review.getInteger("rating");
            count++;
        }
        assertMovie(count == 0 ? 0.0 : (double) total / count, count);
    }
}
