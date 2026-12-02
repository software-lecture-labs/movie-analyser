package com.movieanalyser.support;

import com.mongodb.client.MongoClient;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import org.bson.Document;
import org.bson.types.ObjectId;

/**
 * Çalışan uygulamaya HTTP isteği atar. Taban adres
 * {@code http://localhost:8080/movie-analyser/api} varsayılanıdır.
 */
public final class ApiSupport {

    public static final String BASE = "http://localhost:8080/movie-analyser/api";

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    private ApiSupport() {
    }

    /** Uygulama ayağa kalkana kadar /health bekler. */
    public static void waitUntilReady() throws IOException, InterruptedException {
        Instant deadline = Instant.now().plusSeconds(90);
        while (Instant.now().isBefore(deadline)) {
            try {
                HttpResponse<String> response = send("GET", "/health", null);
                if (response.statusCode() == 200 && response.body().contains("UP")) {
                    return;
                }
            } catch (IOException ignored) {
                // Port henüz dinlemiyorsa tekrar dene
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("Uygulama yanıt vermedi: " + BASE + "/health");
    }

    public static HttpResponse<String> send(String method, String path, String json)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(TIMEOUT);
        if (json == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json));
        }
        return HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    public static JsonObject json(String body) {
        try (JsonReader reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        }
    }

    public static String query(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** Testin yazdığı filmi ve ona bağlı yorumları test veritabanından siler. */
    public static void deleteMovie(String id) {
        try (MongoClient client = MongoTestSupport.client()) {
            var database = MongoTestSupport.database(client);
            database.getCollection("reviews").deleteMany(new Document("movieId", id));
            database.getCollection("movies").deleteOne(new Document("_id", new ObjectId(id)));
            database.getCollection("movies").deleteOne(new Document("_id", id));
        }
    }
}
