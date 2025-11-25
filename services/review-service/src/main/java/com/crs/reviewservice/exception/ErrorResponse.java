package com.crs.reviewservice.exception;


import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;


public record ErrorResponse(
        HttpStatus status,
        String message,
        LocalDateTime timestamp
) {

}
