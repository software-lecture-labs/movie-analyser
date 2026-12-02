package com.movieanalyser.entity;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Film türleri. API'de ve veritabanında {@link #code()} (ör. {@code science_fiction}) kullanılır,
 * arayüzde {@link #label()} gösterilir. Sıra, bir filmin türlerinin her zaman aynı sırada
 * görünmesini sağlar.
 */
public enum Genre {
    DRAMA("Dram"),
    COMEDY("Komedi"),
    THRILLER("Gerilim"),
    SCIENCE_FICTION("Bilim Kurgu"),
    ACTION("Aksiyon"),
    ADVENTURE("Macera"),
    CRIME("Suç"),
    FANTASY("Fantastik"),
    HORROR("Korku"),
    ROMANCE("Romantik"),
    ANIMATION("Animasyon"),
    DOCUMENTARY("Belgesel"),
    BIOGRAPHY("Biyografi"),
    HISTORY("Tarih"),
    WAR("Savaş"),
    MUSIC("Müzik"),
    FAMILY("Aile"),
    MYSTERY("Gizem");

    private final String label;

    Genre(String label) {
        this.label = label;
    }

    /** API'de ve veritabanında kullanılan değer: adın küçük harfli hali. */
    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Arayüzde gösterilen Türkçe ad. */
    public String label() {
        return label;
    }

    /**
     * Koddan türü bulur; büyük/küçük harf ve baştaki/sondaki boşluklar önemsenmez.
     *
     * @throws IllegalArgumentException kod boşsa ya da bilinen bir tür değilse; mesaj geçerli kodları listeler
     */
    public static Genre fromCode(String code) {
        if (code != null && !code.isBlank()) {
            String wanted = code.trim().toLowerCase(Locale.ROOT);
            for (Genre genre : values()) {
                if (genre.code().equals(wanted)) {
                    return genre;
                }
            }
        }
        throw new IllegalArgumentException("tür şunlardan biri olmalı: " + codes() + ", gelen: " + code);
    }

    private static String codes() {
        return Arrays.stream(values()).map(Genre::code).collect(Collectors.joining(", "));
    }
}
