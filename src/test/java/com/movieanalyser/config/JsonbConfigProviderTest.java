package com.movieanalyser.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.movieanalyser.dto.ReviewUserResponse;
import jakarta.json.bind.Jsonb;
import jakarta.ws.rs.ext.Provider;
import org.junit.jupiter.api.Test;

class JsonbConfigProviderTest {

    @Test
    void nullFieldsAreWrittenSoResponsesKeepTheSameShape() throws Exception {
        try (Jsonb jsonb = new JsonbConfigProvider().getContext(Object.class)) {
            assertEquals("{\"id\":\"u1\",\"username\":null}", jsonb.toJson(new ReviewUserResponse("u1", null)));
        }
    }

    @Test
    void providerIsRegistered() {
        assertTrue(JsonbConfigProvider.class.isAnnotationPresent(Provider.class));
    }
}
