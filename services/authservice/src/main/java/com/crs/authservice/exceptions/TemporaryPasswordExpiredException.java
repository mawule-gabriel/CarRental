package com.crs.authservice.exceptions;

public class TemporaryPasswordExpiredException extends RuntimeException {
    public TemporaryPasswordExpiredException(String message) {
        super(message);
    }
}
