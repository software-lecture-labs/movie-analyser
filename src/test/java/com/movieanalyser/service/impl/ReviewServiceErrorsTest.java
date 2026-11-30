package com.movieanalyser.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.entity.Review;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.exception.ConflictException;
import com.movieanalyser.exception.ResourceNotFoundException;
import com.movieanalyser.repository.ReviewRepository;
import com.movieanalyser.repository.ReviewTransactionRepository;
import com.movieanalyser.service.MovieService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Transaction katmanından gelen hataların servisten değişmeden çıktığını (409 ve 404 olarak
 * dönmeleri için) ve servis seviyesindeki sınır değerleri kontrol eder.
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceErrorsTest {

    private static final String USER_ID = "6b060c259c09bf675bb8c53e";
    private static final String MOVIE_ID = "6b060c259c09bf675bb8c53f";
    private static final String REVIEW_ID = "6b060c259c09bf675bb8c540";
    private static final Instant NOW = Instant.parse("2026-11-25T10:00:00Z");

    @Mock
    private ReviewTransactionRepository transactions;

    @Mock
    private ReviewRepository reviews;

    @Mock
    private MovieService movies;

    private ReviewServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReviewServiceImpl(transactions, reviews, movies, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void addPassesConflictThrough() {
        ConflictException conflict = new ConflictException("already reviewed");
        when(transactions.add(any())).thenThrow(conflict);

        ConflictException thrown = assertThrows(ConflictException.class,
                () -> service.addReview(USER_ID, MOVIE_ID, 8, null));

        assertSame(conflict, thrown);
        // Kayıt olmadığı için kaydedilen yorum okunmaya çalışılmaz
        verifyNoInteractions(reviews);
    }

    @Test
    void addPassesMissingMovieThrough() {
        ResourceNotFoundException missing = new ResourceNotFoundException("Movie not found");
        when(transactions.add(any())).thenThrow(missing);

        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class,
                () -> service.addReview(USER_ID, MOVIE_ID, 8, null));

        assertSame(missing, thrown);
        verifyNoInteractions(reviews);
    }

    @Test
    void deleteOfMissingReviewIsNotFound() {
        ResourceNotFoundException missing = new ResourceNotFoundException("Review not found");
        doThrow(missing).when(transactions).delete(REVIEW_ID);

        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class,
                () -> service.deleteReview(REVIEW_ID));

        assertSame(missing, thrown);
    }

    @Test
    void updateWithTooLongCommentIsBusinessRuleAndStoreUntouched() {
        Review stored = Review.create(USER_ID, MOVIE_ID, 5, "eski", NOW);
        when(reviews.findById(REVIEW_ID)).thenReturn(Optional.of(stored));
        String tooLong = "a".repeat(Review.MAX_COMMENT_LENGTH + 1);

        assertThrows(BusinessRuleException.class, () -> service.updateReview(REVIEW_ID, 7, tooLong));

        verifyNoInteractions(transactions);
        assertEquals("eski", stored.getComment());
    }

    @Test
    void addAcceptsBoundaryRatings() {
        when(transactions.add(any())).thenReturn(REVIEW_ID);
        when(reviews.findById(REVIEW_ID)).thenReturn(Optional.of(Review.create(USER_ID, MOVIE_ID, 1, null, NOW)));

        service.addReview(USER_ID, MOVIE_ID, Review.MIN_RATING, null);
        service.addReview(USER_ID, MOVIE_ID, Review.MAX_RATING, null);

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(transactions, times(2)).add(captor.capture());
        assertEquals(List.of(1, 10), captor.getAllValues().stream().map(Review::getRating).toList());
        verifyNoMoreInteractions(transactions);
    }
}
