package com.movieanalyser.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Puan özetinin en düşük (1) ve en yüksek (10) puanlarla ve tek puanlık filmlerle doğru çalıştığını gösterir.
 */
class RatingSummaryBoundaryTest {

    private static final double DELTA = 1e-9;
    private static final int MANY = 100;

    @Test
    void allMinimumRatingsAverageOne() {
        RatingSummary summary = RatingSummary.empty();
        for (int i = 0; i < MANY; i++) {
            summary = summary.add(Review.MIN_RATING);
        }

        assertEquals(1.0, summary.average(), DELTA);
        assertEquals(MANY, summary.count());
    }

    @Test
    void allMaximumRatingsAverageTen() {
        RatingSummary summary = RatingSummary.empty();
        for (int i = 0; i < MANY; i++) {
            summary = summary.add(Review.MAX_RATING);
        }

        assertEquals(10.0, summary.average(), DELTA);
        assertEquals(MANY, summary.count());
    }

    @Test
    void replaceOnSingleRatingUsesNewValue() {
        RatingSummary summary = RatingSummary.empty().add(3).replace(3, 9);

        assertEquals(9.0, summary.average(), DELTA);
        assertEquals(1, summary.count());
    }

    @Test
    void removeDownToOneKeepsRemainingRating() {
        RatingSummary summary = RatingSummary.empty().add(2).add(10).remove(10);

        assertEquals(2.0, summary.average(), DELTA);
        assertEquals(1, summary.count());
    }

    @Test
    void swingBetweenBoundsReturnsToStart() {
        RatingSummary start = RatingSummary.empty().add(1).add(10);

        // Aynı puan iki uç arasında gidip gelince özet başladığı yere döner
        RatingSummary summary = start.replace(1, 10).replace(10, 1);

        assertEquals(5.5, summary.average(), DELTA);
        assertEquals(2, summary.count());
    }
}
