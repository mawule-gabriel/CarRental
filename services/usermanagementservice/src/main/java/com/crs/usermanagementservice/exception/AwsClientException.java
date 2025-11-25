package com.crs.usermanagementservice.exception;

public class AwsClientException extends RuntimeException {

    public AwsClientException(String message, Throwable cause) {
        super(message, cause);
    }

}