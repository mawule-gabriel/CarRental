package com.crs.usermanagementservice.exception;

public class VerificationRequestDoesNotExistException extends RuntimeException {
    public VerificationRequestDoesNotExistException(String message) {
        super(message);
    }
}
