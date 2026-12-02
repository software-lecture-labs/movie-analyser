package com.movieanalyser.entity;

import jakarta.nosql.Column;
import jakarta.nosql.Convert;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import org.eclipse.jnosql.databases.mongodb.mapping.ObjectIdConverter;

/**
 * Kullanıcıların puanlayıp yorumlayabildiği film; "movies" koleksiyonunda saklanır.
 * Ortalama puan ve puan sayısı filmin kendi üzerinde tutulur.
 */
@Entity("movies")
public class Movie {

    private static final String COMBINING_DOT_ABOVE = "\u0307";

    // Kodda String olarak görünür, MongoDB'de ObjectId olarak saklanır; böylece id ile arama eşleşir
    @Id
    @Convert(ObjectIdConverter.class)
    private String id;

    @Column
    private String title;

    // Büyük/küçük harf duyarsız başlık araması için; MongoDB sürücüsü "içerir" sorgusunda
    // büyük/küçük harfe duyarlı olduğundan arama bu alanda yapılır. Yalnızca create hesaplar.
    @Column
    private String titleLower;

    @Column
    private String director;

    @Column
    private int releaseYear;

    @Column
    private String description;

    @Column
    private String posterUrl;

    // Tür kodları (Genre.code()), Genre sırasında ve tekrarsız; "?genre=" filtresi bu alanda arar
    @Column
    private List<String> genres;

    @Column
    private double averageRating;

    @Column
    private int ratingCount;

    // Örtük public parametresiz constructor, eşleme katmanı entity'yi yeniden oluştururken kullanır.

    /**
     * Puanı olmayan yeni bir film oluşturur. Film kaydedilene kadar id null kalır.
     */
    public static Movie create(String title, String director, int releaseYear,
                               String description, String posterUrl) {
        return create(title, director, releaseYear, description, posterUrl, List.of());
    }

    /**
     * Türleriyle birlikte yeni bir film oluşturur. Türler sabit bir sıraya konur ve tekrarlar atılır;
     * {@code null} tür yok demektir.
     */
    public static Movie create(String title, String director, int releaseYear,
                               String description, String posterUrl, Collection<Genre> genres) {
        Movie movie = new Movie();
        movie.genres = genres == null || genres.isEmpty()
                ? List.of()
                : EnumSet.copyOf(genres).stream().map(Genre::code).toList();
        movie.title = title;
        movie.titleLower = normalizeTitle(title);
        movie.director = director;
        movie.releaseYear = releaseYear;
        movie.description = description;
        movie.posterUrl = posterUrl;
        return movie;
    }

    /**
     * Başlığı arama için normalleştirir: baştaki/sondaki boşlukları atar ve küçük harfe çevirir.
     * Kayıtlı başlık ile arama metni aynı yöntemle normalleştirilmelidir, aksi halde eşleşmez.
     * Türkçe büyük "İ" küçük harfe "i" ve birleşik nokta olarak çevrilir; nokta atılır ki
     * "İSTANBUL" araması "istanbul" yazan aramalarla eşleşsin.
     */
    public static String normalizeTitle(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT).replace(COMBINING_DOT_ABOVE, "");
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getTitleLower() {
        return titleLower;
    }

    public String getDirector() {
        return director;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public String getDescription() {
        return description;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    /** Filmin türleri; tür eklenmeden önce kaydedilmiş filmlerde boş liste. */
    public List<Genre> getGenres() {
        return genres == null ? List.of() : genres.stream().map(Genre::fromCode).toList();
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getRatingCount() {
        return ratingCount;
    }
}
