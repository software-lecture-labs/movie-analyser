package com.movieanalyser.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * Yorum düzenlenirken puan ve yorum uzunluğu sınırlarını kontrol eder; reddedilen bir
 * düzenlemeden sonra yorumun hiç değişmediğini doğrular.
 */
class ReviewBoundaryTest {

    private static final Instant CREATED = Instant.parse("2026-11-25T10:00:00Z");
    private static final Instant EDITED = Instant.parse("2026-11-26T10:00:00Z");

    private static Review review() {
        return Review.create("user-1", "movie-1", 5, "ilk yorum", CREATED);
    }

    private static void assertUnchanged(Review review) {
        assertEquals(5, review.getRating());
        assertEquals("ilk yorum", review.getComment());
        assertEquals(CREATED, review.getUpdatedAt());
    }

    @Test
    void editAcceptsBoundaryRatings() {
        Review review = review();

        review.edit(Review.MIN_RATING, null, EDITED);
        assertEquals(1, review.getRating());

        review.edit(Review.MAX_RATING, null, EDITED);
        assertEquals(10, review.getRating());
    }

    @Test
    void editRejectsRatingsOutsideRange() {
        Review review = review();

        assertThrows(IllegalArgumentException.class, () -> review.edit(0, "yeni", EDITED));
        assertThrows(IllegalArgumentException.class, () -> review.edit(11, "yeni", EDITED));

        assertUnchanged(review);
    }

    @Test
    void editAcceptsCommentAtMaxLength() {
        Review review = review();
        String comment = "a".repeat(Review.MAX_COMMENT_LENGTH);

        review.edit(7, comment, EDITED);

        assertEquals(comment, review.getComment());
    }

    @Test
    void editRejectsTooLongCommentAndKeepsState() {
        Review review = review();
        String comment = "a".repeat(Review.MAX_COMMENT_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> review.edit(7, comment, EDITED));

        assertUnchanged(review);
    }

    @Test
    void editRejectsMissingTimestampAndKeepsState() {
        Review review = review();

        assertThrows(NullPointerException.class, () -> review.edit(7, "yeni", null));

        assertUnchanged(review);
    }
}
