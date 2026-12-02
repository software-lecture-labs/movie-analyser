package com.movieanalyser.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Yorum ekleme ve güncelleme isteklerinin kuralları gerçek Bean Validation uygulamasıyla.
 */
class ReviewRequestsTest {

    private static final String ID = "6b060c259c09bf675bb8c53f";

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

    private static <T> Map<String, String> violations(T request) {
        return validator.validate(request).stream().collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(), ConstraintViolation::getMessage));
    }

    @Test
    void boundaryRatingsAndLongestCommentAreAccepted() {
        assertTrue(violations(new CreateReviewRequest(ID, ID, 1, "a".repeat(1000))).isEmpty());
        assertTrue(violations(new CreateReviewRequest(ID, ID, 10, null)).isEmpty());
        assertTrue(violations(new UpdateReviewRequest(10, "a".repeat(1000))).isEmpty());
    }

    @Test
    void createRejectsMissingIdsOutOfRangeRatingAndTooLongComment() {
        assertEquals(Map.of(
                "userId", "boş olamaz",
                "movieId", "boş olamaz",
                "rating", "1 ile 10 arasında olmalı",
                "comment", "en fazla 1000 karakter olabilir"),
                violations(new CreateReviewRequest(" ", null, 0, "a".repeat(1001))));
    }

    @Test
    void updateRejectsOutOfRangeRatingAndTooLongComment() {
        assertEquals(Map.of("rating", "1 ile 10 arasında olmalı", "comment", "en fazla 1000 karakter olabilir"),
                violations(new UpdateReviewRequest(11, "a".repeat(1001))));
    }
}
