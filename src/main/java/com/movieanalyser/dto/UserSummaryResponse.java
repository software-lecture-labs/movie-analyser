package com.movieanalyser.dto;

import com.movieanalyser.entity.Role;
import java.time.Instant;

/**
 * Liste ve tek kullanıcı yanıtı. Kimlik doğrulama gelene kadar e-posta burada yoktur;
 * e-posta yalnızca kayıt yanıtında döner. Rol herkese açıktır.
 */
public record UserSummaryResponse(
        String id,
        String username,
        Role role,
        Instant createdAt) {
}
