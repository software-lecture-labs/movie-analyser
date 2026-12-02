package com.movieanalyser.dto;

/**
 * Puan dağılımında bir puan ve o puanı veren yorum sayısı.
 */
public record RatingCountResponse(int rating, int count) {
}
