package com.crs.usermanagementservice.exception;

import com.crs.usermanagementservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.crs.usermanagementservice.util.Constants.WEBCLIENT_ERROR_MESSAGE;

/**
 * Global exception handler for the user management service.
 * <p>
 * Handles various exceptions thrown by the application and maps them
 * to appropriate HTTP responses with detailed error information.
 * <p>
 * Logs relevant details for troubleshooting and ensures consistent error
 * responses across the API.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles {@link ValidationException} and returns an appropriate HTTP status.
     * <p>
     * Maps specific validation error messages to corresponding HTTP statuses:
     * - Unauthorized access results in 403 FORBIDDEN
     * - Company not found results in 404 NOT FOUND
     * - Other validation errors result in 400 BAD REQUEST
     *
     * @param ex      the thrown ValidationException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Validation failed: {}. Request path: {}", ex.getMessage(), requestPath);
        HttpStatus status;
        if (ex.getMessage().equals("Promotion not found")) {
            status = HttpStatus.NOT_FOUND;
        } else if (ex.getMessage().equals("Unauthorized access: Cannot delete promotion from another company") ||
                ex.getMessage().equals("Unauthorized access to promotion") ||
                ex.getMessage().contains("Unauthorized access")) {
            status = HttpStatus.FORBIDDEN;
        } else if (ex.getMessage().equals("Cannot delete a currently running promotion")) {
            status = HttpStatus.CONFLICT;
        } else if (ex.getMessage().equals(Constants.COMPANY_NOT_FOUND) ||
                ex.getMessage().equals(Constants.BUSINESS_VERIFICATION_NOT_FOUND) ||
                ex.getMessage().equals(Constants.CUSTOMER_LICENSE_NOT_FOUND) ||
                ex.getMessage().equals(Constants.NO_OUTLETS_FOUND) ||
                ex.getMessage().equals(Constants.USER_NOT_FOUND) ||
                ex.getMessage().equals(Constants.USER_NOT_FOUND_BY_EMAIL)) {
            status = HttpStatus.NOT_FOUND;
        } else {
            status = HttpStatus.BAD_REQUEST;
        }

        ErrorResponse errorResponse = new ErrorResponse();
        return new ResponseEntity<>(errorResponse, status);
    }

    /**
     * Handles {@link ResourceNotFoundException} and returns a 404 NOT FOUND.
     *
     * @param ex      the thrown ResourceNotFoundException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Resource not found: {}. Request path: {}", ex.getMessage(), requestPath);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles {@link UnauthorizedException} and returns a 403 FORBIDDEN.
     *
     * @param ex      the thrown UnauthorizedException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Unauthorized access: {}. Request path: {}", ex.getMessage(), requestPath);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * Handles {@link UserManagementException} and returns a 500 INTERNAL SERVER ERROR.
     * <p>
     * Logs the error details and returns a generic error message to the client.
     *
     * @param ex      the thrown UserManagementException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(UserManagementException.class)
    public ResponseEntity<ErrorResponse> handleUserManagementException(UserManagementException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.error("An unexpected user management error occurred: {}. Request path: {}", ex.getMessage(), requestPath, ex);
        ErrorResponse errorResponse = new ErrorResponse();
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles {@link MethodArgumentNotValidException} for validation errors in request bodies.
     * <p>
     * Collects all field validation errors and returns them in a structured format.
     *
     * @param ex      the thrown MethodArgumentNotValidException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Validation error in request body. Request path: {}", requestPath);

        Map<String, String> validationErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value",
                        (error1, error2) -> error1 + ", " + error2
                ));

        ErrorResponse errorResponse = new ErrorResponse(
        );
        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put("validationErrors", validationErrors);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles {@link HttpMessageNotReadableException} for malformed JSON requests.
     *
     * @param ex      the thrown HttpMessageNotReadableException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Malformed request body. Request path: {}", requestPath);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles {@link MissingServletRequestParameterException} for missing required parameters.
     *
     * @param ex      the thrown MissingServletRequestParameterException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameter(MissingServletRequestParameterException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Missing required parameter: {}. Request path: {}", ex.getParameterName(), requestPath);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles {@link MethodArgumentTypeMismatchException} for type conversion errors.
     *
     * @param ex      the thrown MethodArgumentTypeMismatchException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("Type mismatch for parameter: {}. Request path: {}", ex.getName(), requestPath);
        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles {@link DataIntegrityViolationException} for database constraint violations.
     *
     * @param ex      the thrown DataIntegrityViolationException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.error("Data integrity violation. Request path: {}", requestPath, ex);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handles {@link DataAccessException} for database access errors.
     *
     * @param ex      the thrown DataAccessException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.error("Database access error. Request path: {}", requestPath, ex);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles {@link MaxUploadSizeExceededException} for file upload size limit violations.
     *
     * @param ex      the thrown MaxUploadSizeExceededException
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.warn("File upload size exceeded. Request path: {}", requestPath);

        ErrorResponse errorResponse = new ErrorResponse(
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.PAYLOAD_TOO_LARGE);
    }

    /**
     * Handles {@link WebClientCallException} for errors during external service calls.
     * <p>
     * Returns a 503 SERVICE UNAVAILABLE status with a generic error message.
     *
     * @param ex the thrown WebClientCallException
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(WebClientCallException.class)
    public ResponseEntity<ErrorResponse> handleWebClientCallException(WebClientCallException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                WEBCLIENT_ERROR_MESSAGE,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, HttpStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * Handles all other exceptions not specifically handled by the above methods.
     * <p>
     * Logs the error details and returns a generic internal server error response.
     *
     * @param ex      the thrown Exception
     * @param request the current web request context
     * @return a ResponseEntity with an {@link ErrorResponse} and HTTP status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        String requestPath = request.getDescription(false);
        LOG.error("An unexpected error occurred. Request path: {}", requestPath, ex);
        ErrorResponse errorResponse = new ErrorResponse();
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}