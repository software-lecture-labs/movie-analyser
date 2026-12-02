package com.movieanalyser.mapper;

import com.movieanalyser.dto.UserResponse;
import com.movieanalyser.entity.User;

/**
 * Kullanıcı entity'sini istemciye dönen DTO'ya çevirir. Entity REST katmanına çıkmaz
 * ve parola hash'i kopyalanmaz.
 */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}
