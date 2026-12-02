package com.movieanalyser.dto;

import java.util.List;

/**
 * İstemciye dönen film bilgisi; ortalama puan ve yorum sayısı dahil.
 */
public record MovieResponse(
        String id,
        String title,
        String director,
        int releaseYear,
        String description,
        String posterUrl,
        List<String> genres,
        double averageRating,
        int ratingCount) {
}
