package com.crs.usermanagementservice.exception;

/**
 * Custom exception for customer processing failures.
 * This exception is thrown when the customer processing encounters an error.
 */
public class CustomerProcessingException extends RuntimeException {

    public CustomerProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}