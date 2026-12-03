package com.movieanalyser.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Yeni film isteğinin kuralları gerçek Bean Validation uygulamasıyla denenir; mesajlar
 * Payara'daki gibi yorumlanır ({@code {max}} yerine sayı gelir).
 */
class CreateMovieRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static CreateMovieRequest request(String title, int year, String posterUrl, List<String> genres) {
        return new CreateMovieRequest(title, "Bong Joon-ho", year, null, posterUrl, genres);
    }

    /** Alan adı → mesaj. */
    private static Map<String, String> violations(CreateMovieRequest request) {
        return validator.validate(request).stream().collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(), ConstraintViolation::getMessage));
    }

    @Test
    void validRequestHasNoViolations() {
        assertTrue(violations(request("Parazit", 2019, "https://example.com/p.jpg", List.of("drama"))).isEmpty());
    }

    @Test
    void acceptsHttpAndHttpsPosterAddresses() {
        assertTrue(violations(request("A", 2019, "http://example.com/a/b.png?w=300", null)).isEmpty());
        assertTrue(violations(request("A", 2019, "HTTPS://EXAMPLE.COM/P.JPG", null)).isEmpty());
    }

    @Test
    void rejectsOtherSchemesAndMalformedPosterAddresses() {
        // Afiş sayfada <img src> olarak kullanılır; javascript: veya data: adresleri kabul edilmez
        for (String url : List.of("javascript:alert(1)", "data:image/png;base64,AAAA", "ftp://example.com/p.jpg",
                "example.com/p.jpg", "https://", "https://example.com/a b.jpg")) {
            assertEquals(Map.of("posterUrl", "http veya https ile başlayan bir adres olmalı"),
                    violations(request("A", 2019, url, null)), url);
        }
    }

    @Test
    void messagesAreTurkishWithLimitsFilledIn() {
        Map<String, String> result = violations(request("x".repeat(201), 1887, null,
                List.of("drama", "comedy", "war", "music")));

        assertEquals(Map.of(
                "title", "en fazla 200 karakter olabilir",
                "releaseYear", "en az 1888 olmalı",
                "genres", "en fazla 3 tür seçilebilir"), result);
    }

    @Test
    void blankTitleIsRejected() {
        assertEquals(Map.of("title", "boş olamaz"), violations(request(" ", 2019, null, null)));
    }
}
