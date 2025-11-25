package com.crs.authservice.exceptions;

public class RoleNotAvailableException extends RuntimeException {
    public RoleNotAvailableException(String message) {
        super(message);
    }
}
