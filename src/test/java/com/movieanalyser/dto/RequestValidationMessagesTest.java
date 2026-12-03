package com.movieanalyser.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Constraint;
import com.movieanalyser.controller.MovieResource;
import com.movieanalyser.controller.ReviewResource;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * İstek DTO'larındaki doğrulama mesajları açıkça yazılmış olmalı.
 *
 * <p>Varsayılan mesajlar ({@code {jakarta.validation...}}) sunucunun diline göre değişir:
 * bir makinede Türkçe, CI'da İngilizce olur. API'nin dili sabit kalsın diye her kısıtın
 * kendi mesajı olmalı.</p>
 */
class RequestValidationMessagesTest {

    // Yeni bir istek DTO'su eklendiğinde bu listeye de eklenmeli.
    private static final List<Class<? extends Record>> REQUESTS = List.of(
            CreateMovieRequest.class, CreateReviewRequest.class, UpdateReviewRequest.class);

    @Test
    void everyConstraintHasExplicitMessage() throws ReflectiveOperationException {
        List<String> defaults = new ArrayList<>();
        for (Class<? extends Record> request : REQUESTS) {
            for (RecordComponent component : request.getRecordComponents()) {
                for (Annotation annotation : component.getAccessor().getDeclaringClass()
                        .getDeclaredField(component.getName()).getAnnotations()) {
                    if (isConstraint(annotation) && message(annotation).startsWith("{")) {
                        defaults.add(request.getSimpleName() + "." + component.getName()
                                + " @" + annotation.annotationType().getSimpleName());
                    }
                }
            }
        }

        assertTrue(defaults.isEmpty(), "Varsayılan mesaj kullanan kısıtlar: " + defaults);
    }

    // Gövde parametresi alan uç noktaları; yeni bir yazma uç noktası eklendiğinde buraya da eklenmeli.
    private static final List<Class<?>> RESOURCES = List.of(MovieResource.class, ReviewResource.class);

    @Test
    void everyConstraintOnEndpointParametersHasExplicitMessage() throws ReflectiveOperationException {
        List<String> defaults = new ArrayList<>();
        for (Class<?> resource : RESOURCES) {
            for (Method method : resource.getDeclaredMethods()) {
                for (Parameter parameter : method.getParameters()) {
                    for (Annotation annotation : parameter.getAnnotations()) {
                        if (isConstraint(annotation) && message(annotation).startsWith("{")) {
                            defaults.add(resource.getSimpleName() + "." + method.getName()
                                    + " @" + annotation.annotationType().getSimpleName());
                        }
                    }
                }
            }
        }

        assertTrue(defaults.isEmpty(), "Varsayılan mesaj kullanan kısıtlar: " + defaults);
    }

    private static boolean isConstraint(Annotation annotation) {
        return annotation.annotationType().isAnnotationPresent(Constraint.class);
    }

    private static String message(Annotation annotation) throws ReflectiveOperationException {
        return (String) annotation.annotationType().getMethod("message").invoke(annotation);
    }
}
