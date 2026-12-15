package com.babel.employee.exception;

import org.springframework.http.HttpStatus;

/**
 * Base class of the service custom exceptions. Each subtype declares the HTTP status and error code it maps to.
 */
public abstract class EmployeeServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final HttpStatus status;
    private final String code;

    protected EmployeeServiceException(String message, HttpStatus status, String code) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
