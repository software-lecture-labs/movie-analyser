package com.movieanalyser.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.movieanalyser.exception.BusinessRuleException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ReaderInterceptorContext;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class RequestBodyReadInterceptorTest {

    private final RequestBodyReadInterceptor interceptor = new RequestBodyReadInterceptor();

    @Test
    void unreadableBodyBecomesBusinessRuleErrorWithTurkishMessage() throws IOException {
        ReaderInterceptorContext context = mock(ReaderInterceptorContext.class);
        ProcessingException cause = new ProcessingException("Error deserializing object from entity stream.");
        when(context.proceed()).thenThrow(cause);

        // BusinessRuleException 400 ve mesajıyla döner; BadRequestException'ın mesajı istemciye gitmiyordu
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> interceptor.aroundReadFrom(context));

        assertEquals(RequestBodyReadInterceptor.MESSAGE, exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void readableBodyIsReturnedUnchanged() throws IOException {
        ReaderInterceptorContext context = mock(ReaderInterceptorContext.class);
        Object body = new Object();
        when(context.proceed()).thenReturn(body);

        assertSame(body, interceptor.aroundReadFrom(context));
    }

    @Test
    void interceptorIsRegisteredAsProvider() {
        assertTrue(RequestBodyReadInterceptor.class.isAnnotationPresent(Provider.class));
    }
}
