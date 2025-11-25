package com.crs.reviewservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import static com.crs.reviewservice.util.CustomMessages.REVIEW_CREATION_FAILED;
import static com.crs.reviewservice.util.CustomMessages.UNAUTHORIZED_ACTION;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String INTERNAL_SERVER_ERROR_MESSAGE = "An unexpected error occurred";
    private static final String NOT_FOUND_ERROR_MESSAGE = "Resource not found";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        logException(e);
        var response = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                INTERNAL_SERVER_ERROR_MESSAGE,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException e) {
        logException(e);
        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND,
                NOT_FOUND_ERROR_MESSAGE,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedExceptions(UnauthorizedException e) {
        logException(e);
        var response = new ErrorResponse(
                HttpStatus.UNAUTHORIZED,
                UNAUTHORIZED_ACTION,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ReviewCreationException.class)
    public ResponseEntity<ErrorResponse> handleReviewCreationException(ReviewCreationException e) {
        logException(e);
        var response = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                REVIEW_CREATION_FAILED,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }


    public void logException(Exception e) {
        log.error(INTERNAL_SERVER_ERROR_MESSAGE + " {}", String.valueOf(e));
    }

}
