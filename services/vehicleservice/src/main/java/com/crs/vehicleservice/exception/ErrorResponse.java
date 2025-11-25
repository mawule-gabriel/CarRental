package com.crs.vehicleservice.exception;


import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
public record ErrorResponse(
        HttpStatus status,
        String message,
        Map<String, String> errors,
        LocalDateTime timestamp
) {
    public static ErrorResponseBuilder builder() {
        return new ErrorResponseBuilder();
    }

    public static class ErrorResponseBuilder {
        private HttpStatus status;
        private String message;
        private Map<String, String> errors = new HashMap<>();
        private LocalDateTime timestamp;

        public ErrorResponseBuilder status(HttpStatus status) {
            this.status = status;
            return this;
        }

        public ErrorResponseBuilder message(String message) {
            this.message = message;
            return this;
        }

        public ErrorResponseBuilder errors(Map<String, String> errors) {
            this.errors.putAll(errors);
            return this;
        }

        public ErrorResponseBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(status, message, errors, timestamp);
        }
    }
}
