package com.crs.usermanagementservice.exception;

/**
 * Exception thrown when there is an error during the license upload process.
 */
public class LicenseUploadException extends RuntimeException {
    public LicenseUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}