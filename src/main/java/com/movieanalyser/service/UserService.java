package com.movieanalyser.service;

import com.movieanalyser.entity.User;
import jakarta.data.page.Page;

/**
 * Kullanıcı kaydı, getirme ve listeleme.
 * Düz parola bu katmandan dışarı çıkmaz; saklanan değer yalnızca hash'tir.
 */
public interface UserService {

    /** Kayıt parolası bundan kısa olamaz. */
    int MIN_PASSWORD_LENGTH = 8;

    /**
     * Yeni kullanıcı kaydeder. E-posta küçük harfle saklanır, parola hash'lenir.
     * Parola en az {@value #MIN_PASSWORD_LENGTH} karakter olmalıdır.
     *
     * @throws com.movieanalyser.exception.BusinessRuleException kullanıcı adı, e-posta veya parola kuralı çiğnenirse
     * @throws com.movieanalyser.exception.ConflictException kullanıcı adı veya e-posta daha önce alınmışsa
     */
    User register(String username, String email, String rawPassword);

    /**
     * @throws com.movieanalyser.exception.ResourceNotFoundException id bozuksa ya da kullanıcı yoksa
     */
    User getUser(String id);

    /**
     * Kullanıcıları kullanıcı adına göre, sayfa sayfa döndürür.
     *
     * @throws com.movieanalyser.exception.BusinessRuleException sayfa bilgisi geçersizse
     */
    Page<User> listUsers(int page, int size);
}
