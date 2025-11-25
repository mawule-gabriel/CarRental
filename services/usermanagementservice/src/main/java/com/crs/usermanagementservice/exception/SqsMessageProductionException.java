package com.crs.usermanagementservice.exception;

import lombok.Getter;

@Getter
public class SqsMessageProductionException extends RuntimeException {
    private final String queueName;

    public SqsMessageProductionException(String message, Throwable cause, String queueName) {
        super(message, cause);
        this.queueName = queueName;
    }

}
