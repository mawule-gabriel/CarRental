package com.crs.usermanagementservice.exception;

public class EmployeeProcessingException extends RuntimeException {

    public EmployeeProcessingException(String message) {
        super(message);
    }

    public EmployeeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}