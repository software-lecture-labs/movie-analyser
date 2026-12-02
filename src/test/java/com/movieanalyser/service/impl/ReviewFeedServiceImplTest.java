package com.movieanalyser.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.entity.Movie;
import com.movieanalyser.entity.Review;
import com.movieanalyser.entity.User;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.repository.ReviewRepository;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.RecentReviews;
import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewFeedServiceImplTest {

    private static final String MOVIE_ID = "6b060c259c09bf675bb8c53f";
    private static final String USER_A = "6b060c259c09bf675bb8c53e";
    private static final String USER_B = "6b060c259c09bf675bb8c541";
    private static final Instant NOW = Instant.parse("2026-11-28T10:00:00Z");

    @Mock
    private ReviewRepository reviews;

    @Mock
    private MovieRepository movies;

    @Mock
    private UserRepository users;

    @Mock
    private Page<Review> page;

    private ReviewFeedServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReviewFeedServiceImpl(reviews, movies, users);
    }

    @Test
    @SuppressWarnings("unchecked")
    void listsNewestFirstAndReadsEachMovieAndUserOnce() {
        Review first = Review.create(USER_A, MOVIE_ID, 9, "Final çok sert.", NOW);
        Review second = Review.create(USER_B, MOVIE_ID, 7, null, NOW);
        Movie movie = Movie.create("Parazit", "Bong Joon-ho", 2019, null, null);
        User userA = User.create("ela", "ela@ornek.com", "hash", NOW);
        when(page.content()).thenReturn(List.of(first, second));
        when(reviews.findAll(any(PageRequest.class), any(Order.class))).thenReturn(page);
        when(movies.findById(MOVIE_ID)).thenReturn(Optional.of(movie));
        when(users.findById(USER_A)).thenReturn(Optional.of(userA));
        when(users.findById(USER_B)).thenReturn(Optional.empty());

        RecentReviews result = service.listRecent(2, 10);

        assertSame(page, result.reviews());
        assertSame(movie, result.movieOf(first));
        assertSame(movie, result.movieOf(second));
        assertSame(userA, result.userOf(first));
        // Silinmiş ya da bulunamayan kullanıcı akışı bozmaz
        assertNull(result.userOf(second));
        // İki yorum aynı filmde; film bir kez okunur
        verify(movies, times(1)).findById(MOVIE_ID);

        ArgumentCaptor<PageRequest> request = ArgumentCaptor.forClass(PageRequest.class);
        ArgumentCaptor<Order<Review>> order = ArgumentCaptor.forClass(Order.class);
        verify(reviews).findAll(request.capture(), order.capture());
        assertEquals(2, request.getValue().page());
        assertEquals(10, request.getValue().size());
        assertEquals("createdAt", order.getValue().sorts().get(0).property());
        assertTrue(order.getValue().sorts().get(0).isDescending());
        assertEquals("id", order.getValue().sorts().get(1).property());
        assertTrue(order.getValue().sorts().get(1).isDescending());
    }

    @Test
    @SuppressWarnings("unchecked")
    void emptyPageNeedsNoLookups() {
        when(page.content()).thenReturn(List.of());
        when(reviews.findAll(any(PageRequest.class), any(Order.class))).thenReturn(page);

        RecentReviews result = service.listRecent(1, 20);

        assertTrue(result.movies().isEmpty());
        verifyNoInteractions(movies, users);
    }

    @Test
    void invalidPageIsRejectedWithoutTouchingRepositories() {
        assertThrows(BusinessRuleException.class, () -> service.listRecent(0, 20));
        assertThrows(BusinessRuleException.class, () -> service.listRecent(1, 101));

        verifyNoInteractions(reviews, movies, users);
    }
}
