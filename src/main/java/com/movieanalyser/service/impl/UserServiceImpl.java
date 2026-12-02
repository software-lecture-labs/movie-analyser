package com.movieanalyser.service.impl;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.movieanalyser.entity.EntityIds;
import com.movieanalyser.entity.User;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.exception.ConflictException;
import com.movieanalyser.exception.ResourceNotFoundException;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.PasswordHasher;
import com.movieanalyser.service.UserService;
import jakarta.data.Order;
import jakarta.data.Sort;
import jakarta.data.page.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.util.function.Supplier;

/**
 * Kayıt kurallarını uygular ve okuma/yazmayı {@link UserRepository}'ye bırakır.
 * Aynı kullanıcı adı veya e-posta hem önceden bakılarak hem de veritabanının unique
 * index'i ihlal edilirse çakışma olarak bildirilir.
 */
@ApplicationScoped
public class UserServiceImpl implements UserService {

    // Liste sırası: kullanıcı adı, aynı adlarda id; sayfalar arasında kayma olmasın diye
    private static final Order<User> BY_USERNAME = Order.by(Sort.asc("username"), Sort.asc("id"));

    // User.create parola hash'inin boş olmadığını da kontrol eder. Asıl hash pahalı olduğu için
    // önce bu değerle ad ve e-posta doğrulanır; bu ara kullanıcı kaydedilmez.
    private static final String VALIDATION_HASH = "pending";

    private UserRepository users;
    private PasswordHasher hasher;
    private Clock clock;

    @Inject
    public UserServiceImpl(UserRepository users, PasswordHasher hasher, Clock clock) {
        this.users = users;
        this.hasher = hasher;
        this.clock = clock;
    }

    /** CDI'nin bu application scoped bean için proxy oluşturabilmesi için gerekli. */
    protected UserServiceImpl() {
        // doğrudan kullanılmaz
    }

    @Override
    public User register(String username, String email, String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new BusinessRuleException("parola boş olamaz");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessRuleException("parola en az " + MIN_PASSWORD_LENGTH + " karakter olmalı");
        }
        // PBKDF2 bilerek yavaş. Ad veya e-posta doluysa hash hesaplanmadan çakışma dönülür.
        User normalized = applyRules(() -> User.create(username, email, VALIDATION_HASH, clock.instant()));
        if (users.findByUsername(normalized.getUsername()).isPresent()) {
            throw new ConflictException("Bu kullanıcı adı alınmış");
        }
        if (users.findByEmail(normalized.getEmail()).isPresent()) {
            throw new ConflictException("Bu e-posta adresi alınmış");
        }
        User user = applyRules(() -> User.create(
                normalized.getUsername(), normalized.getEmail(), hasher.hash(rawPassword), clock.instant()));
        try {
            return users.save(user);
        } catch (MongoWriteException e) {
            // İki kayıt aynı anda gelirse ön kontrol yetişmez; unique index ikinciyi reddeder.
            // Diğer yazma hataları çakışma değildir, olduğu gibi yukarı çıkar.
            if (e.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) {
                throw e;
            }
            throw new ConflictException("Bu kullanıcı adı veya e-posta adresi alınmış", e);
        }
    }

    @Override
    public User getUser(String id) {
        if (!EntityIds.isValid(id)) {
            throw new ResourceNotFoundException("Kullanıcı bulunamadı: " + id);
        }
        return users.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + id));
    }

    @Override
    public Page<User> listUsers(int page, int size) {
        return users.findAll(Paging.of(page, size), BY_USERNAME);
    }

    /** Çiğnenen bir entity kuralını doğrulama hatasına çevirir. */
    private static User applyRules(Supplier<User> action) {
        try {
            return action.get();
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(e.getMessage(), e);
        }
    }
}
