package com.crs.authservice.exceptions;

public class NeedToResetPasswordException extends RuntimeException {
    public NeedToResetPasswordException(String message) {
        super(message);
    }
}
