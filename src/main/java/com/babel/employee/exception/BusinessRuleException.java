package com.babel.employee.exception;

import com.babel.employee.constant.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Thrown when a request is well formed but breaks a business rule (e.g. age not matching the birth date).
 */
public class BusinessRuleException extends EmployeeServiceException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY, ErrorMessages.CODE_BUSINESS_RULE);
    }
}
