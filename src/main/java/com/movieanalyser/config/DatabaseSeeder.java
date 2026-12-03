package com.movieanalyser.config;

import com.movieanalyser.config.SampleData.SeedMovie;
import com.movieanalyser.config.SampleData.SeedReview;
import com.movieanalyser.config.SampleData.SeedUser;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.User;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.ReviewRepository;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.MovieService;
import com.movieanalyser.service.PasswordHasher;
import com.movieanalyser.service.ReviewService;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * İstenirse açılışta örnek veriyi bir kez yazar. {@code seed.on-start} kapalıysa
 * (varsayılan) veya işaret kullanıcısı zaten varsa hiçbir şey yapmaz. Yorumlar
 * servisten geçer; filmin puanı da aynı transaction içinde güncellenir.
 */
@ApplicationScoped
public class DatabaseSeeder {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Clock clock;
    private final MovieService movies;
    private final ReviewService reviews;
    private final MovieRepository movieRepository;
    private final ReviewRepository reviewRepository;
    private final boolean seedOnStart;

    @Inject
    public DatabaseSeeder(UserRepository users, PasswordHasher hasher, Clock clock,
                          MovieService movies, ReviewService reviews,
                          MovieRepository movieRepository, ReviewRepository reviewRepository,
                          @ConfigProperty(name = "seed.on-start", defaultValue = "false")
                          boolean seedOnStart) {
        this.users = users;
        this.hasher = hasher;
        this.clock = clock;
        this.movies = movies;
        this.reviews = reviews;
        this.movieRepository = movieRepository;
        this.reviewRepository = reviewRepository;
        this.seedOnStart = seedOnStart;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected DatabaseSeeder() {
        this(null, null, null, null, null, null, null, false);
    }

    /**
     * İndeks kurucunun önceliği yoktur; CDI bunu {@code APPLICATION + 500} sayar.
     * Daha büyük değer sonra çalışır, böylece benzersiz indeksler veri yazılmadan hazır olur.
     */
    public void onStartup(@Observes @Priority(Interceptor.Priority.APPLICATION + 1000)
                          @Initialized(ApplicationScoped.class) Object event) {
        seed();
    }

    void seed() {
        if (!seedOnStart || users.findByUsername(SampleData.MARKER_USERNAME).isPresent()) {
            return;
        }
        String hash = hasher.hash(SampleData.PASSWORD);
        Map<String, String> userIds = new HashMap<>();
        for (SeedUser sample : SampleData.users()) {
            if (!isMarker(sample)) {
                userIds.put(sample.username(), userId(sample, hash));
            }
        }
        Map<String, String> movieIds = new HashMap<>();
        for (SeedMovie sample : SampleData.movies()) {
            movieIds.put(sample.title(), movieId(sample));
        }
        for (SeedReview sample : SampleData.reviews()) {
            addReviewIfAbsent(sample, userIds, movieIds);
        }
        // İşaret kullanıcısı en sonda yazılır. Yükleme yarıda kalırsa admin henüz yoktur
        // ve sonraki açılış eksik kullanıcı, film ve yorumu tamamlar.
        for (SeedUser sample : SampleData.users()) {
            if (isMarker(sample)) {
                userIds.put(sample.username(), userId(sample, hash));
            }
        }
        LOGGER.info(() -> "Seeded sample data: " + userIds.size() + " users, " + movieIds.size()
                + " movies, " + SampleData.reviews().size() + " reviews");
    }

    private String userId(SeedUser sample, String hash) {
        Optional<User> existing = users.findByUsername(sample.username());
        if (existing.isPresent()) {
            return existing.get().getId();
        }
        User user = User.create(sample.username(), sample.email(), hash, clock.instant(), sample.role());
        return users.save(user).getId();
    }

    private String movieId(SeedMovie sample) {
        Optional<Movie> existing = movieRepository.findByTitleLower(Movie.normalizeTitle(sample.title()));
        if (existing.isPresent()) {
            return existing.get().getId();
        }
        return movies.addMovie(sample.title(), sample.director(), sample.releaseYear(),
                sample.description(), null, sample.genres()).getId();
    }

    private void addReviewIfAbsent(SeedReview sample, Map<String, String> userIds,
                                   Map<String, String> movieIds) {
        String userId = userIds.get(sample.username());
        String movieId = movieIds.get(sample.movieTitle());
        if (reviewRepository.findByUserIdAndMovieId(userId, movieId).isPresent()) {
            return;
        }
        reviews.addReview(userId, movieId, sample.rating(), sample.comment());
    }

    private static boolean isMarker(SeedUser sample) {
        return SampleData.MARKER_USERNAME.equals(sample.username());
    }
}
