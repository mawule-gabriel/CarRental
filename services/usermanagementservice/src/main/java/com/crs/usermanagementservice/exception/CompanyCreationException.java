package com.crs.usermanagementservice.exception;

/**
 * Custom exception for company creation failures.
 * This exception is thrown when the company creation process encounters an error.
 */
public class CompanyCreationException extends RuntimeException {


    /**
     * Constructs a new CompanyCreationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public CompanyCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}