package com.babel.employee.exception;

import com.babel.employee.constant.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Thrown when an employee id does not exist.
 */
public class EmployeeNotFoundException extends EmployeeServiceException {

    private static final long serialVersionUID = 1L;

    public EmployeeNotFoundException(Long id) {
        super(String.format(ErrorMessages.EMPLOYEE_NOT_FOUND, id), HttpStatus.NOT_FOUND, ErrorMessages.CODE_NOT_FOUND);
    }
}
