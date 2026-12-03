package com.movieanalyser.dto;

/**
 * Bir yorumu yazan kullanıcının özeti. Kullanıcı bulunamazsa yalnızca {@code id} doludur.
 */
public record ReviewUserResponse(String id, String username) {
}
