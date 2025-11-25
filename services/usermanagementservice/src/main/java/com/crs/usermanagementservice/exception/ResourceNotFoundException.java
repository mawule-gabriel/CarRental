package com.crs.usermanagementservice.exception;

/**
 * Exception thrown when a requested resource is not found.
 * This is a runtime exception that can be used to indicate
 * that a specific resource (like an outlet or employee) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}