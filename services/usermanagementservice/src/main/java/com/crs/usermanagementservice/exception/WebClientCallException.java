package com.crs.usermanagementservice.exception;

import org.springframework.web.reactive.function.client.WebClientException;

public class WebClientCallException extends WebClientException {
    public WebClientCallException(String message) {
        super(message);
    }
}
