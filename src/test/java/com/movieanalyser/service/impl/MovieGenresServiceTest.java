package com.movieanalyser.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.movieanalyser.entity.Genre;
import com.movieanalyser.entity.Movie;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.repository.MovieRepository;
import com.movieanalyser.service.MovieSort;
import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Film eklerken türlerin çözülmesi ve film listesinin türe göre filtrelenmesi.
 */
@ExtendWith(MockitoExtension.class)
class MovieGenresServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-28T10:00:00Z");

    @Mock
    private MovieRepository movies;

    @Mock
    private Page<Movie> page;

    private MovieServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MovieServiceImpl(movies, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void addStoresGivenGenres() {
        when(movies.save(any(Movie.class))).thenAnswer(call -> call.getArgument(0));

        Movie movie = service.addMovie("Parazit", "Bong Joon-ho", 2019, null, null, List.of("Thriller", " drama "));

        assertEquals(List.of(Genre.DRAMA, Genre.THRILLER), movie.getGenres());
    }

    @Test
    void addWithoutGenresStoresNone() {
        when(movies.save(any(Movie.class))).thenAnswer(call -> call.getArgument(0));

        assertTrue(service.addMovie("Vizontele", "Yılmaz Erdoğan", 2001, null, null, null).getGenres().isEmpty());
    }

    @Test
    void addRejectsUnknownGenreWithoutSaving() {
        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.addMovie("Parazit", "Bong Joon-ho", 2019, null, null, List.of("drama", "uzay")));

        assertTrue(e.getMessage().contains("uzay"), e.getMessage());
        verify(movies, never()).save(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void listByGenreQueriesThatGenreWithRequestedOrder() {
        when(movies.findByGenres(eq("drama"), any(PageRequest.class), any(Order.class))).thenReturn(page);

        assertSame(page, service.listMovies(2, 10, MovieSort.RATING, "Drama"));

        ArgumentCaptor<PageRequest> request = ArgumentCaptor.forClass(PageRequest.class);
        ArgumentCaptor<Order<Movie>> order = ArgumentCaptor.forClass(Order.class);
        verify(movies).findByGenres(eq("drama"), request.capture(), order.capture());
        assertEquals(2, request.getValue().page());
        assertEquals("averageRating", order.getValue().sorts().get(0).property());
        verify(movies, never()).findAll(any(PageRequest.class), any(Order.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listWithBlankGenreListsAllMovies() {
        when(movies.findAll(any(PageRequest.class), any(Order.class))).thenReturn(page);

        assertSame(page, service.listMovies(1, 20, MovieSort.TITLE, " "));
    }

    @Test
    void listRejectsUnknownGenreWithoutTouchingRepository() {
        assertThrows(BusinessRuleException.class, () -> service.listMovies(1, 20, MovieSort.TITLE, "uzay"));

        verifyNoInteractions(movies);
    }
}
