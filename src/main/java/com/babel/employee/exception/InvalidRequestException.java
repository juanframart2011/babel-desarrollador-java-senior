package com.babel.employee.exception;

import com.babel.employee.constant.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Thrown when a request cannot be processed because of its content (e.g. an empty update).
 */
public class InvalidRequestException extends EmployeeServiceException {

    private static final long serialVersionUID = 1L;

    public InvalidRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, ErrorMessages.CODE_BAD_REQUEST);
    }
}
