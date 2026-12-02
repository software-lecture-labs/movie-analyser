package com.movieanalyser.mapper;

import com.movieanalyser.dto.UserResponse;
import com.movieanalyser.dto.UserSummaryResponse;
import com.movieanalyser.entity.User;

/**
 * Kullanıcı entity'sini istemciye dönen DTO'ya çevirir. Entity REST katmanına çıkmaz
 * ve parola hash'i kopyalanmaz. E-posta yalnızca kayıt yanıtındadır.
 */
public final class UserMapper {

    private UserMapper() {
    }

    /** Kayıt yanıtı. E-posta bu yanıtta kalır; parola hash'i kopyalanmaz. */
    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }

    /** Liste ve tek kullanıcı. Giriş olmadığı için e-posta dışarı çıkmaz. */
    public static UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreatedAt());
    }
}
