package com.crs.usermanagementservice.exception;

public class ValidationException extends UserManagementException{
    public ValidationException(String message){
        super(message);
    }

    public ValidationException(String message, Throwable cause){
        super(message, cause);
    }
}
