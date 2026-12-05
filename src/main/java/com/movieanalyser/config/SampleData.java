package com.movieanalyser.config;

import com.movieanalyser.entity.Role;
import java.util.List;
import java.util.Objects;

/**
 * Uygulama ilk açıldığında yüklenebilecek örnek kullanıcı, film ve yorumlar.
 * Yönetici adı ve ortak parola burada durmaz; ortam değişkeninden okunur.
 * Parola kayıt sırasında hash'lenir.
 */
public final class SampleData {

    private SampleData() {
    }

    /**
     * Örnek kullanıcılar. İlk kayıt yöneticidir; kullanıcı adı çağırandan gelir.
     * E-postası bu ada göre {@code ad@movieanalyser.local} olur.
     */
    public static List<SeedUser> users(String adminUsername) {
        Objects.requireNonNull(adminUsername, "adminUsername");
        return List.of(
                new SeedUser(adminUsername, adminUsername + "@movieanalyser.local", Role.ADMIN),
                new SeedUser("seyma", "seyma@movieanalyser.local", Role.USER),
                new SeedUser("ela", "ela@movieanalyser.local", Role.USER));
    }

    public static List<SeedMovie> movies() {
        return List.of(
                new SeedMovie("Inception", "Christopher Nolan", 2010,
                        "Rüya içinde rüya kuran bir hırsızın son işi.",
                        List.of("science_fiction", "thriller")),
                new SeedMovie("Esaretin Bedeli", "Frank Darabont", 1994,
                        "Haksız yere hapsedilen bir adamın uzun dostluğu.",
                        List.of("drama")),
                new SeedMovie("Parazit", "Bong Joon-ho", 2019,
                        "İki ailenin aynı evde kesişen hayatı.",
                        List.of("drama", "thriller")),
                new SeedMovie("Interstellar", "Christopher Nolan", 2014,
                        "Dünya tükenirken başka bir gezegen arayan yolculuk.",
                        List.of("science_fiction", "adventure")),
                new SeedMovie("Amelie", "Jean-Pierre Jeunet", 2001,
                        "Paris'te başkalarının hayatına dokunan çekingen bir genç kadın.",
                        List.of("comedy", "romance")),
                new SeedMovie("Kara Şövalye", "Christopher Nolan", 2008,
                        "Gotham'ı kaosa sürükleyen bir suçluyla yüzleşme.",
                        List.of("action", "crime")));
    }

    public static List<SeedReview> reviews() {
        return List.of(
                new SeedReview("seyma", "Inception", 9, "Kurgu yerli yerinde, ikinci kez de izlenir."),
                new SeedReview("ela", "Inception", 8, "Finali tartışmalı ama tempo hiç düşmüyor."),
                new SeedReview("seyma", "Parazit", 10, "Her sahnenin bir karşılığı var."),
                new SeedReview("ela", "Esaretin Bedeli", 9, "Umut teması abartısız duruyor."),
                new SeedReview("seyma", "Kara Şövalye", 9, "Suç filmi olarak da çok sağlam."),
                new SeedReview("ela", "Interstellar", 8, "Bilim kurgu ile duyguyu aynı anda taşıyor."));
    }

    /** Örnek kullanıcı. */
    public record SeedUser(String username, String email, Role role) {
    }

    /** Örnek film. Tür kodları en fazla üç tanedir. */
    public record SeedMovie(String title, String director, int releaseYear, String description,
                            List<String> genres) {
    }

    /** Örnek yorum. Kullanıcı adı ve film başlığı yukarıdaki listelerden gelir. */
    public record SeedReview(String username, String movieTitle, int rating, String comment) {
    }
}
