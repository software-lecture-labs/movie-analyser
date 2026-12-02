package com.movieanalyser.dto;

import java.time.Instant;

/**
 * Son yorumlar akışındaki bir yorum: filmi ve yazanı da özetlenir, böylece akış ek istek olmadan gösterilir.
 */
public record RecentReviewResponse(
        String id,
        int rating,
        String comment,
        Instant createdAt,
        Instant updatedAt,
        ReviewMovieResponse movie,
        ReviewUserResponse user) {
}
