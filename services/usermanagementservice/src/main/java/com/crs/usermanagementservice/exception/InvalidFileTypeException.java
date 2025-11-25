package com.crs.usermanagementservice.exception;

/**
 * Exception thrown when an invalid file type is encountered during file upload.
 * This is typically used to enforce restrictions on the types of files that can be uploaded.
 */
public class InvalidFileTypeException extends RuntimeException {
    public InvalidFileTypeException(String message) {
        super(message);
    }
}