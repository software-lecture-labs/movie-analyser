package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.movieanalyser.dto.CreateUserRequest;
import com.movieanalyser.dto.PageResponse;
import com.movieanalyser.dto.UserResponse;
import com.movieanalyser.entity.User;
import com.movieanalyser.exception.BusinessRuleException;
import com.movieanalyser.service.UserService;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserResourceTest {

    private static final Instant CREATED = Instant.parse("2026-11-29T10:00:00Z");

    @Mock
    private UserService users;

    private UserResource resource;

    @BeforeEach
    void setUp() {
        resource = new UserResource(users);
    }

    @Test
    void registerReturns201WithUserLocationAndNoPassword() {
        User stored = User.create("seyma", "seyma@example.com", "hash", CREATED);
        when(users.register("seyma", "seyma@example.com", "gizli-parola")).thenReturn(stored);
        UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));

        try (Response response = resource.register(
                new CreateUserRequest("seyma", "seyma@example.com", "gizli-parola"), uriInfo)) {
            assertEquals(201, response.getStatus());
            UserResponse body = (UserResponse) response.getEntity();
            assertEquals("seyma", body.username());
            assertEquals("seyma@example.com", body.email());
            assertEquals(CREATED, body.createdAt());
            // Kayıt yolu /users/register; adres tek kullanıcının yolu olmalı, kayıt yolunun altı değil.
            // Mock servis id üretmediği için son parça "null".
            assertEquals(URI.create("http://localhost/api/users/null"), response.getLocation());
        }
    }

    @Test
    void getReturnsMappedUser() {
        when(users.getUser("6b060c259c09bf675bb8c53f"))
                .thenReturn(User.create("seyma", "seyma@example.com", "hash", CREATED));

        UserResponse response = resource.get("6b060c259c09bf675bb8c53f");

        assertEquals("seyma", response.username());
        assertEquals("seyma@example.com", response.email());
    }

    @Test
    void listWithNonNumericPageIs400() {
        assertThrows(BusinessRuleException.class, () -> resource.list("abc", null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listUsesDefaultsAndReturnsPage() {
        Page<User> page = mock(Page.class);
        when(page.content()).thenReturn(List.of(User.create("seyma", "seyma@example.com", "hash", CREATED)));
        when(page.pageRequest()).thenReturn(PageRequest.ofPage(1).size(20));
        when(users.listUsers(1, 20)).thenReturn(page);

        PageResponse<UserResponse> response = resource.list(null, null);

        assertEquals(1, response.content().size());
        assertEquals("seyma", response.content().get(0).username());
        assertEquals(1, response.page());
        assertEquals(20, response.size());
    }
}
