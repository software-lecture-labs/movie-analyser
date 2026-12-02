package com.movieanalyser.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Constraint;
import java.lang.annotation.Annotation;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Kayıt isteğindeki doğrulama mesajları açıkça Türkçe yazılmış olmalı.
 * Varsayılan mesaj sunucunun diline göre değişir; API'nin dili sabit kalır.
 */
class CreateUserRequestMessagesTest {

    @Test
    void everyConstraintHasExplicitTurkishMessage() throws ReflectiveOperationException {
        List<String> defaults = new ArrayList<>();
        for (RecordComponent component : CreateUserRequest.class.getRecordComponents()) {
            for (Annotation annotation : CreateUserRequest.class.getDeclaredField(component.getName())
                    .getAnnotations()) {
                if (!annotation.annotationType().isAnnotationPresent(Constraint.class)) {
                    continue;
                }
                String message = (String) annotation.annotationType().getMethod("message").invoke(annotation);
                if (message.startsWith("{")) {
                    defaults.add(component.getName() + " @" + annotation.annotationType().getSimpleName());
                }
            }
        }

        assertTrue(defaults.isEmpty(), "Varsayılan mesaj kullanan kısıtlar: " + defaults);
    }
}
