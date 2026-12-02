package com.movieanalyser.dto;

import java.time.Instant;

/**
 * İstemciye dönen kullanıcı bilgisi. Parola hash'i burada yoktur, dışarı çıkmaz.
 */
public record UserResponse(
        String id,
        String username,
        String email,
        Instant createdAt) {
}
