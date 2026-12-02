package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.dto.PageResponse;
import com.movieanalyser.dto.RecentReviewResponse;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.service.RecentReviews;
import com.movieanalyser.service.ReviewFeedService;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecentReviewsResourceTest {

    private static final String MOVIE_ID = "6b060c259c09bf675bb8c53f";

    @Mock
    private ReviewFeedService feed;

    @Test
    @SuppressWarnings("unchecked")
    void returnsPageOfReviewsWithMovieTitles() {
        Review review = Review.create("6b060c259c09bf675bb8c53e", MOVIE_ID, 8, null,
                Instant.parse("2026-11-28T10:00:00Z"));
        Page<Review> page = mock(Page.class);
        when(page.content()).thenReturn(List.of(review));
        when(page.pageRequest()).thenReturn(PageRequest.ofPage(1).size(20));
        when(feed.listRecent(1, 20)).thenReturn(new RecentReviews(page,
                Map.of(MOVIE_ID, Movie.create("Mustang", "Deniz Gamze Ergüven", 2015, null, null)), Map.of()));

        PageResponse<RecentReviewResponse> response = new RecentReviewsResource(feed).list(null, null);

        assertEquals(1, response.content().size());
        assertEquals("Mustang", response.content().get(0).movie().title());
        assertEquals(8, response.content().get(0).rating());
    }

    @Test
    void nonNumericSizeIs400() {
        assertThrows(BusinessRuleException.class, () -> new RecentReviewsResource(feed).list("1", "çok"));
        verifyNoInteractions(feed);
    }
}
