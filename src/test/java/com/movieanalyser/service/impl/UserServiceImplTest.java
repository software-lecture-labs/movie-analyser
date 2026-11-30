package com.movieanalyser.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.mongodb.MongoWriteException;
import com.mongodb.ServerAddress;
import com.mongodb.WriteError;
import com.movieanalyser.entity.User;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.exception.ConflictException;
import com.movieanalyser.exception.ResourceNotFoundException;
import com.movieanalyser.repository.UserRepository;
import com.movieanalyser.service.PasswordHasher;
import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.bson.BsonDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String USER_ID = "6b060c259c09bf675bb8c53f";
    private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
    private static final String HASH = "pbkdf2_sha256$1$c2FsdA==$aGFzaA==";

    @Mock
    private UserRepository users;

    @Mock
    private PasswordHasher hasher;

    @Mock
    private Page<User> page;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(users, hasher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void registerHashesPasswordAndStoresNormalizedUser() {
        when(hasher.hash("gizli-parola")).thenReturn(HASH);
        when(users.findByUsername("seyma")).thenReturn(Optional.empty());
        when(users.findByEmail("seyma@example.com")).thenReturn(Optional.empty());
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User saved = service.register("  seyma  ", "  Seyma@Example.com ", "gizli-parola");

        assertEquals("seyma", saved.getUsername());
        assertEquals("seyma@example.com", saved.getEmail());
        assertEquals(HASH, saved.getPasswordHash());
        assertEquals(NOW, saved.getCreatedAt());
        verify(hasher).hash("gizli-parola");
    }

    @Test
    void registerRejectsBlankPasswordBeforeTouchingStore() {
        assertThrows(BusinessRuleException.class, () -> service.register("seyma", "seyma@example.com", "  "));
        verifyNoInteractions(users, hasher);
    }

    @Test
    void registerRejectsPasswordShorterThanEight() {
        BusinessRuleException error = assertThrows(BusinessRuleException.class,
                () -> service.register("seyma", "seyma@example.com", "1234567"));

        assertEquals("parola en az 8 karakter olmalı", error.getMessage());
        verifyNoInteractions(users, hasher);
    }

    @Test
    void registerRejectsInvalidUsernameAsBusinessRule() {
        when(hasher.hash("gizli-parola")).thenReturn(HASH);

        assertThrows(BusinessRuleException.class, () -> service.register("ab", "seyma@example.com", "gizli-parola"));
        verify(users, never()).save(any());
    }

    @Test
    void registerRejectsTakenUsername() {
        when(hasher.hash("gizli-parola")).thenReturn(HASH);
        when(users.findByUsername("seyma")).thenReturn(Optional.of(existing("seyma", "baska@example.com")));

        assertThrows(ConflictException.class, () -> service.register("seyma", "seyma@example.com", "gizli-parola"));
        verify(users, never()).findByEmail(any());
        verify(users, never()).save(any());
    }

    @Test
    void registerLooksUpEmailInLowerCaseAndRejectsTakenAddress() {
        when(hasher.hash("gizli-parola")).thenReturn(HASH);
        when(users.findByUsername("seyma")).thenReturn(Optional.empty());
        when(users.findByEmail("seyma@example.com")).thenReturn(Optional.of(existing("baska", "seyma@example.com")));

        assertThrows(ConflictException.class,
                () -> service.register("seyma", "SEYMA@example.com", "gizli-parola"));

        verify(users).findByEmail("seyma@example.com");
        verify(users, never()).save(any());
    }

    @Test
    void registerTurnsDuplicateKeyFromDatabaseIntoConflict() {
        when(hasher.hash("gizli-parola")).thenReturn(HASH);
        when(users.findByUsername("seyma")).thenReturn(Optional.empty());
        when(users.findByEmail("seyma@example.com")).thenReturn(Optional.empty());
        when(users.save(any(User.class))).thenThrow(duplicateKey());

        assertThrows(ConflictException.class, () -> service.register("seyma", "seyma@example.com", "gizli-parola"));
    }

    @Test
    void getRejectsMalformedIdWithoutTouchingRepository() {
        assertThrows(ResourceNotFoundException.class, () -> service.getUser("abc"));
        verifyNoInteractions(users);
    }

    @Test
    void getOfMissingUserIsNotFound() {
        when(users.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getUser(USER_ID));
    }

    @Test
    void getReturnsUser() {
        User user = existing("seyma", "seyma@example.com");
        when(users.findById(USER_ID)).thenReturn(Optional.of(user));

        assertSame(user, service.getUser(USER_ID));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listUsesRequestedPageSortedByUsername() {
        when(users.findAll(any(PageRequest.class), any(Order.class))).thenReturn(page);

        assertSame(page, service.listUsers(2, 10));

        ArgumentCaptor<PageRequest> request = ArgumentCaptor.forClass(PageRequest.class);
        verify(users).findAll(request.capture(), any(Order.class));
        assertEquals(2, request.getValue().page());
        assertEquals(10, request.getValue().size());
    }

    @Test
    void listRejectsInvalidPage() {
        assertThrows(BusinessRuleException.class, () -> service.listUsers(0, 10));
        verifyNoInteractions(users);
    }

    private static User existing(String username, String email) {
        return User.create(username, email, HASH, NOW);
    }

    private static MongoWriteException duplicateKey() {
        return new MongoWriteException(
                new WriteError(11000, "E11000 duplicate key", new BsonDocument()), new ServerAddress());
    }
}
