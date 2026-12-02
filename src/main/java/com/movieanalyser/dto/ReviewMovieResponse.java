package com.movieanalyser.dto;

import java.util.List;

/**
 * Bir yorumun yanında gösterilen film özeti. Film bulunamazsa yalnızca {@code id} doludur.
 */
public record ReviewMovieResponse(String id, String title, Integer releaseYear, String posterUrl,
                                  List<String> genres) {
}
