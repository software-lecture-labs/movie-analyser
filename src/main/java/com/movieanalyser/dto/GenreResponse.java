package com.movieanalyser.dto;

/**
 * Bir film türü: API'de kullanılan kod ve arayüzde gösterilen Türkçe ad.
 */
public record GenreResponse(String code, String label) {
}
