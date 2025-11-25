package com.crs.reviewservice.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

 class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    private GlobalExceptionHandler spyGlobalExceptionHandler;

    @BeforeEach
     void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
        spyGlobalExceptionHandler = spy(globalExceptionHandler);
    }

    @Test
     void testHandleGenericExceptionWithRuntimeException() {
        RuntimeException exception = new RuntimeException("Generic error message");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 1, 1, 12, 0, 0);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleGenericException(exception);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getBody().status());
            assertEquals("An unexpected error occurred", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleGenericExceptionWithNullPointerException() {
        NullPointerException exception = new NullPointerException("Null pointer error");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 2, 15, 10, 30, 0);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleGenericException(exception);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getBody().status());
            assertEquals("An unexpected error occurred", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleNotFoundExceptionWithCustomMessage() {
        NotFoundException exception = new NotFoundException("Resource with id 123 not found");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 3, 10, 14, 45, 30);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleNotFoundException(exception);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.NOT_FOUND, response.getBody().status());
            assertEquals("Resource not found", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleNotFoundExceptionWithEmptyMessage() {
        NotFoundException exception = new NotFoundException("");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 4, 5, 9, 15, 45);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleNotFoundException(exception);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.NOT_FOUND, response.getBody().status());
            assertEquals("Resource not found", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleUnauthorizedExceptionsWithAccessDenied() {
        UnauthorizedException exception = new UnauthorizedException("Access denied for user");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 5, 20, 16, 30, 0);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleUnauthorizedExceptions(exception);
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.UNAUTHORIZED, response.getBody().status());
            assertEquals("You do not have permission to perform this action", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleUnauthorizedExceptionsWithInvalidToken() {
        UnauthorizedException exception = new UnauthorizedException("Invalid token");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 6, 1, 8, 0, 0);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleUnauthorizedExceptions(exception);
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.UNAUTHORIZED, response.getBody().status());
            assertEquals("You do not have permission to perform this action", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleReviewCreationExceptionWithValidationError() {
        ReviewCreationException exception = new ReviewCreationException("Failed to create review");
        LocalDateTime fixedTime = LocalDateTime.of(2024, 7, 15, 13, 45, 0);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleReviewCreationException(exception);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getBody().status());
            assertEquals("Failed to create review", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testHandleReviewCreationExceptionWithCauseException() {
        RuntimeException cause = new RuntimeException("Database connection failed");
        ReviewCreationException exception = new ReviewCreationException("Failed to save review", cause);
        LocalDateTime fixedTime = LocalDateTime.of(2024, 8, 30, 11, 20, 15);
        doNothing().when(spyGlobalExceptionHandler).logException(exception);
        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedTime);
            ResponseEntity<ErrorResponse> response = spyGlobalExceptionHandler.handleReviewCreationException(exception);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertThat(response.getBody(), is(notNullValue()));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getBody().status());
            assertEquals("Failed to create review", response.getBody().message());
            assertEquals(fixedTime, response.getBody().timestamp());
            verify(spyGlobalExceptionHandler, atLeast(1)).logException(exception);
        }
    }

    @Test
     void testLogExceptionWithRuntimeException() {
        RuntimeException exception = new RuntimeException("Test runtime exception");
        globalExceptionHandler.logException(exception);
        assertThat(globalExceptionHandler, is(notNullValue()));
    }

    @Test
     void testLogExceptionWithNotFoundException() {
        NotFoundException exception = new NotFoundException("Test not found exception");
        globalExceptionHandler.logException(exception);
        assertThat(globalExceptionHandler, is(notNullValue()));
    }

    @Test
     void testLogExceptionWithUnauthorizedException() {
        UnauthorizedException exception = new UnauthorizedException("Test unauthorized exception");
        globalExceptionHandler.logException(exception);
        assertThat(globalExceptionHandler, is(notNullValue()));
    }

    @Test
     void testLogExceptionWithReviewCreationException() {
        ReviewCreationException exception = new ReviewCreationException("Test review creation exception");
        globalExceptionHandler.logException(exception);
        assertThat(globalExceptionHandler, is(notNullValue()));
    }

    @Test
     void testLogExceptionWithNullPointerException() {
        NullPointerException exception = new NullPointerException("Test null pointer exception");
        globalExceptionHandler.logException(exception);
        assertThat(globalExceptionHandler, is(notNullValue()));
    }

    @Test
     void testGlobalExceptionHandlerInstantiation() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        assertThat(handler, is(notNullValue()));
    }
}
