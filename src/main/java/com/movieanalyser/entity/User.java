package com.movieanalyser.entity;

import jakarta.nosql.Column;
import jakarta.nosql.Convert;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import org.eclipse.jnosql.databases.mongodb.mapping.ObjectIdConverter;

/**
 * Kayıtlı kullanıcı; "users" koleksiyonunda saklanır.
 * Kullanıcı adı ve e-posta benzersizdir, bu unique index'lerle sağlanır. Düz parola
 * hiçbir zaman saklanmaz, yalnızca parola hash'leyicinin ürettiği hash saklanır.
 * Kayıt {@link Role#USER} olur.
 */
@Entity("users")
public class User {

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 30;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    // Kullanıcı adı URL'de ve ekranda kullanılacağı için yalnızca İngilizce harf, rakam, nokta,
    // alt çizgi ve tire; boşluk, @, emoji ve Türkçe karakter olmaz
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");

    // Kodda String olarak görünür, MongoDB'de ObjectId olarak saklanır; böylece id ile arama eşleşir
    @Id
    @Convert(ObjectIdConverter.class)
    private String id;

    @Column
    private String username;

    @Column
    private String email;

    @Column
    private String passwordHash;

    @Column
    private Role role;

    @Column
    @Convert(InstantDateConverter.class)
    private Instant createdAt;

    // Örtük public parametresiz constructor, eşleme katmanı entity'yi yeniden oluştururken kullanır.

    /**
     * Yeni bir kullanıcı oluşturur. Kullanıcı kaydedilene kadar id null kalır.
     * Rol verilmezse {@link Role#USER} atanır.
     * Kullanıcı adı ve e-posta, kontrol edilip saklanmadan önce baştaki/sondaki boşluklardan arındırılır.
     */
    public static User create(String username, String email, String passwordHash, Instant now) {
        return create(username, email, passwordHash, now, Role.USER);
    }

    /**
     * Rolü açıkça verilen kullanıcı. {@code role} boş olamaz.
     */
    public static User create(String username, String email, String passwordHash, Instant now, Role role) {
        String cleanUsername = requireNotBlank(username, "username");
        // E-posta küçük harfle saklanır; böylece Selim@example.com ile selim@Example.com aynı
        // değer olur ve unique index ikisini de yakalar. Locale.ROOT, Türkçe yerel ayarda
        // "I" harfinin noktasız "ı" olmasını önler.
        String cleanEmail = requireNotBlank(email, "email").toLowerCase(Locale.ROOT);
        requireNotBlank(passwordHash, "passwordHash");
        validateUsername(cleanUsername);
        validateEmail(cleanEmail);
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(role, "role");

        User user = new User();
        user.username = cleanUsername;
        user.email = cleanEmail;
        user.passwordHash = passwordHash;
        user.role = role;
        // MongoDB tarihleri milisaniye hassasiyetinde saklar; yuvarlamak bellekteki değeri
        // veritabanından okunan değerle aynı tutar.
        user.createdAt = now.truncatedTo(ChronoUnit.MILLIS);
        return user;
    }

    private static void validateUsername(String value) {
        if (value.length() < MIN_USERNAME_LENGTH || value.length() > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException("username " + MIN_USERNAME_LENGTH + " ile "
                    + MAX_USERNAME_LENGTH + " karakter arasında olmalı");
        }
        if (!USERNAME_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "username yalnızca harf, rakam, nokta, alt çizgi ve tire içerebilir");
        }
    }

    private static void validateEmail(String value) {
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("email geçerli bir e-posta adresi değil");
        }
    }

    private static String requireNotBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " boş olamaz");
        }
        return value.trim();
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Eski kayıtlarda bu alan yoktur. Okununca {@link Role#USER} döner;
     * yanıtta {@code null} rol çıkmaz.
     */
    public Role getRole() {
        return role == null ? Role.USER : role;
    }

    /** Eski belgede rol alanı yoktur; test bu durumu kurar. */
    void withoutStoredRole() {
        role = null;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
