package com.movieanalyser.dto;

import java.time.Instant;

/**
 * Liste ve tek kullanıcı yanıtı. Kimlik doğrulama gelene kadar e-posta burada yoktur;
 * e-posta yalnızca kayıt yanıtında döner.
 */
public record UserSummaryResponse(
        String id,
        String username,
        Instant createdAt) {
}
