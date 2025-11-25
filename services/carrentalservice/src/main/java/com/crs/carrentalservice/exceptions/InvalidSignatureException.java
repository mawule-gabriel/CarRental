package com.crs.carrentalservice.exceptions;

import org.springframework.security.access.AccessDeniedException;

public class InvalidSignatureException extends AccessDeniedException {
    public InvalidSignatureException(String message) {
        super(message);
    }
}
