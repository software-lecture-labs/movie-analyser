package com.movieanalyser.config;

import com.movieanalyser.config.SampleData.SeedMovie;
import com.movieanalyser.config.SampleData.SeedReview;
import com.movieanalyser.config.SampleData.SeedUser;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.User;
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
import java.util.logging.Logger;

/**
 * İstenirse açılışta örnek veriyi bir kez yazar. Bayrak kapalıysa veya işaret
 * kullanıcısı zaten varsa hiçbir şey yapmaz. Yorumlar servisten geçer; filmin
 * puanı da aynı transaction içinde güncellenir.
 */
@ApplicationScoped
public class DatabaseSeeder {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Clock clock;
    private final MovieService movies;
    private final ReviewService reviews;

    @Inject
    public DatabaseSeeder(UserRepository users, PasswordHasher hasher, Clock clock,
                          MovieService movies, ReviewService reviews) {
        this.users = users;
        this.hasher = hasher;
        this.clock = clock;
        this.movies = movies;
        this.reviews = reviews;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected DatabaseSeeder() {
        this(null, null, null, null, null);
    }

    /**
     * İndeksler varsayılan öncelikle kurulur. Bu gözlemci daha düşük öncelik aldığı
     * için onlardan sonra çalışır.
     */
    public void onStartup(@Observes @Priority(Interceptor.Priority.APPLICATION - 100)
                          @Initialized(ApplicationScoped.class) Object event) {
        seed(isEnabled());
    }

    /** {@code seed.on-start} sistem özelliği, yoksa {@code SEED_ON_START} ortam değişkeni. */
    static boolean isEnabled() {
        String value = System.getProperty("seed.on-start");
        if (value == null || value.isBlank()) {
            value = System.getenv("SEED_ON_START");
        }
        return value != null && "true".equalsIgnoreCase(value.trim());
    }

    void seed(boolean enabled) {
        if (!enabled || users.findByUsername(SampleData.MARKER_USERNAME).isPresent()) {
            return;
        }
        String hash = hasher.hash(SampleData.PASSWORD);
        Map<String, String> userIds = new HashMap<>();
        for (SeedUser sample : SampleData.users()) {
            User user = User.create(sample.username(), sample.email(), hash, clock.instant(), sample.role());
            userIds.put(sample.username(), users.save(user).getId());
        }
        Map<String, String> movieIds = new HashMap<>();
        for (SeedMovie sample : SampleData.movies()) {
            Movie movie = movies.addMovie(sample.title(), sample.director(), sample.releaseYear(),
                    sample.description(), null, sample.genres());
            movieIds.put(sample.title(), movie.getId());
        }
        for (SeedReview sample : SampleData.reviews()) {
            reviews.addReview(userIds.get(sample.username()), movieIds.get(sample.movieTitle()),
                    sample.rating(), sample.comment());
        }
        LOGGER.info(() -> "Seeded sample data: " + userIds.size() + " users, " + movieIds.size()
                + " movies, " + SampleData.reviews().size() + " reviews");
    }
}
