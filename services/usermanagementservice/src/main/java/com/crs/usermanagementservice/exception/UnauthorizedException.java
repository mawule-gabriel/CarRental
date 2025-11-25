package com.crs.usermanagementservice.exception;

/**
 * Exception thrown when a user is unauthorized to perform an action.
 * This exception extends RuntimeException and is used to indicate
 * that the user does not have the necessary permissions.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}