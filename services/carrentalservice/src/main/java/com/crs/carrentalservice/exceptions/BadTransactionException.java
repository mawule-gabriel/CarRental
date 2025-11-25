package com.crs.carrentalservice.exceptions;

public class BadTransactionException extends RuntimeException {
    public BadTransactionException(String message) {
        super(message);
    }
}
