package com.movieanalyser.service.impl;

import com.movieanalyser.entity.EntityIds;
import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.exception.ResourceNotFoundException;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.MovieSort;
import jakarta.data.Order;
import jakarta.data.Sort;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Film kurallarını uygular ve okuma/yazmayı {@link MovieRepository}'ye bırakır.
 */
@ApplicationScoped
public class MovieServiceImpl implements MovieService {

    /** Bilinen ilk film 1888 yapımı; daha eski bir yıl yazım hatasıdır. */
    static final int FIRST_FILM_YEAR = 1888;

    /** Duyurulmuş ama henüz çıkmamış filmler için birkaç yıl ileri izin verilir. */
    static final int MAX_YEARS_AHEAD = 5;

    // Her sıralama en sonda id ile biter; sayfalar arasında kayma olmasın diye.
    // Bu sıralamalara uygun index'ler MongoIndexes'te tanımlı.
    private static final Order<Movie> BY_TITLE = Order.by(Sort.asc("titleLower"), Sort.asc("id"));
    private static final Order<Movie> BY_RATING =
            Order.by(Sort.desc("averageRating"), Sort.desc("ratingCount"), Sort.asc("id"));
    private static final Order<Movie> BY_YEAR =
            Order.by(Sort.desc("releaseYear"), Sort.asc("titleLower"), Sort.asc("id"));

    private MovieRepository movies;
    private Clock clock;

    @Inject
    public MovieServiceImpl(MovieRepository movies, Clock clock) {
        this.movies = movies;
        this.clock = clock;
    }

    /** CDI'nin bu application scoped bean için proxy oluşturabilmesi için gerekli. */
    protected MovieServiceImpl() {
        // doğrudan kullanılmaz
    }

    @Override
    public Movie addMovie(String title, String director, int releaseYear, String description, String posterUrl,
                          List<String> genres) {
        requireText(title, "title");
        requireText(director, "director");
        int latestYear = LocalDate.now(clock).getYear() + MAX_YEARS_AHEAD;
        if (releaseYear < FIRST_FILM_YEAR || releaseYear > latestYear) {
            throw new BusinessRuleException("releaseYear " + FIRST_FILM_YEAR + " ile " + latestYear
                    + " arasında olmalı, gelen: " + releaseYear);
        }
        List<Genre> parsed = genres == null ? List.of() : genres.stream().map(MovieServiceImpl::genre).toList();
        return movies.save(Movie.create(title.trim(), director.trim(), releaseYear, description, posterUrl, parsed));
    }

    @Override
    public Movie getMovie(String id) {
        if (!EntityIds.isValid(id)) {
            throw new ResourceNotFoundException("Film bulunamadı: " + id);
        }
        return movies.findById(id).orElseThrow(() -> new ResourceNotFoundException("Film bulunamadı: " + id));
    }

    @Override
    public Page<Movie> listMovies(int page, int size, MovieSort sort, String genre) {
        PageRequest request = Paging.of(page, size);
        Order<Movie> order = switch (sort) {
            case RATING -> BY_RATING;
            case YEAR -> BY_YEAR;
            case TITLE -> BY_TITLE;
        };
        if (genre == null || genre.isBlank()) {
            return movies.findAll(request, order);
        }
        return movies.findByGenres(genre(genre).code(), request, order);
    }

    @Override
    public Page<Movie> searchMovies(String query, int page, int size) {
        requireText(query, "q");
        // Kayıtlı başlıklarla aynı yöntemle normalleştirilir, yoksa eşleşmez
        return movies.findByTitleLowerContainsOrderByTitleLowerAscIdAsc(
                Movie.normalizeTitle(query), Paging.of(page, size));
    }

    /** Bilinmeyen tür kodu istemci hatasıdır (400); mesaj geçerli kodları listeler. */
    private static Genre genre(String code) {
        try {
            return Genre.fromCode(code);
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(e.getMessage(), e);
        }
    }

        private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(name + " boş olamaz");
        }
    }
}
