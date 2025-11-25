package com.crs.usermanagementservice.exception;

import lombok.Getter;

@Getter
public class S3ServiceException extends RuntimeException {
    private final int statusCode;

    public S3ServiceException(String message, Throwable cause, int statusCode) {
        super(message, cause);
        this.statusCode = statusCode;
    }

}