package com.crs.usermanagementservice.exception;

public class LicenseAlreadyExistsException extends RuntimeException {
    public LicenseAlreadyExistsException(String message) {
        super(message);
    }
}
