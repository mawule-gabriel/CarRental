package com.crs.authservice.exceptions;

public class InvalidAccountVerificationTokenException extends RuntimeException {
    public InvalidAccountVerificationTokenException(String message) {
        super(message);
    }
}
