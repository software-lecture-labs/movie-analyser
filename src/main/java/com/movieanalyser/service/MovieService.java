package com.movieanalyser.service;

import com.movieanalyser.entity.Movie;
import jakarta.data.page.Page;
import java.util.List;

/**
 * Film ekleme, getirme, listeleme ve başlığa göre arama.
 */
public interface MovieService {

    /**
     * Yeni bir film ekler.
     *
     * @param genres tür kodları ({@code drama}, {@code science_fiction}...); {@code null} tür yok demektir
     * @throws com.movieanalyser.exception.BusinessRuleException başlık/yönetmen boşsa, yıl geçersizse
     *                                                          ya da bilinmeyen bir tür varsa
     */
    Movie addMovie(String title, String director, int releaseYear, String description, String posterUrl,
                   List<String> genres);

    /**
     * @throws com.movieanalyser.exception.ResourceNotFoundException id bozuksa ya da film yoksa
     */
    Movie getMovie(String id);

    /**
     * Filmleri istenen sırayla, sayfa sayfa döndürür; tür verilirse yalnızca o türdekileri.
     *
     * @param genre tür kodu; boş ya da {@code null} ise tüm filmler
     * @throws com.movieanalyser.exception.BusinessRuleException sayfa bilgisi geçersizse ya da tür bilinmiyorsa
     */
    Page<Movie> listMovies(int page, int size, MovieSort sort, String genre);

    /**
     * Başlığında arama metni geçen filmler; büyük/küçük harf ve Türkçe "İ" farkı gözetilmez.
     *
     * @throws com.movieanalyser.exception.BusinessRuleException arama metni boşsa ya da sayfa bilgisi geçersizse
     */
    Page<Movie> searchMovies(String query, int page, int size);
}
