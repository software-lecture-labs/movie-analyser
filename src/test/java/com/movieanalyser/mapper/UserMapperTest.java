package com.movieanalyser.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.movieanalyser.dto.UserResponse;
import com.movieanalyser.dto.UserSummaryResponse;
import com.movieanalyser.entity.Role;
import com.movieanalyser.entity.User;
import java.time.Instant;
import java.util.Arrays;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class UserMapperTest {

    private static final Instant CREATED = Instant.parse("2026-11-29T10:00:00Z");

    @Test
    void copiesPublicFieldsAndLeavesOutThePasswordHash() {
        User user = User.create("seyma", "Seyma@Example.com", "hash", CREATED);

        UserResponse response = UserMapper.toResponse(user);

        assertNull(response.id());
        assertEquals("seyma", response.username());
        assertEquals("seyma@example.com", response.email());
        assertEquals(Role.USER, response.role());
        assertEquals(CREATED, response.createdAt());
        assertFalse(Arrays.stream(UserResponse.class.getRecordComponents())
                .anyMatch(component -> component.getName().toLowerCase(Locale.ROOT).contains("password")));
    }

    @Test
    void summaryLeavesOutEmailAndPasswordHash() {
        User user = User.create("seyma", "Seyma@Example.com", "hash", CREATED);

        UserSummaryResponse response = UserMapper.toSummary(user);

        assertNull(response.id());
        assertEquals("seyma", response.username());
        assertEquals(Role.USER, response.role());
        assertEquals(CREATED, response.createdAt());
        assertFalse(Arrays.stream(UserSummaryResponse.class.getRecordComponents())
                .anyMatch(component -> {
                    String name = component.getName().toLowerCase(Locale.ROOT);
                    return "email".equals(name) || name.contains("password");
                }));
    }
}
