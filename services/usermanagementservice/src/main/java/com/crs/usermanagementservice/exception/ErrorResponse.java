package com.crs.usermanagementservice.exception;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A standard structure for sending error details in API responses.
 * <p>
 * Encapsulates the HTTP status code, error message, and the timestamp
 * when the error occurred.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}
