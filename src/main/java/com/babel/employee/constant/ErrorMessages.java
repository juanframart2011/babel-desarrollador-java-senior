package com.babel.employee.constant;

/**
 * Error codes and messages returned to API consumers.
 */
public final class ErrorMessages {

    public static final String EMPLOYEE_NOT_FOUND = "Employee with id %d was not found";
    public static final String AGE_MISMATCH = "Age %d does not match the birth date %s (expected %d)";
    public static final String EMPTY_UPDATE = "At least one field must be provided to update the employee";
    public static final String VALIDATION_FAILED = "Request validation failed";
    public static final String MALFORMED_REQUEST = "Malformed JSON request or invalid field format";
    public static final String INVALID_PARAMETER = "Invalid value '%s' for parameter '%s'";
    public static final String MISSING_PARAMETER = "Required parameter '%s' is missing";
    public static final String METHOD_NOT_ALLOWED = "HTTP method %s is not supported for this endpoint";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Content type is not supported, use application/json";
    public static final String CONCURRENT_MODIFICATION = "The employee was modified by another request, retry the operation";
    public static final String DATA_INTEGRITY = "The request violates a data integrity constraint";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred, contact support with the correlation id";
    public static final String RESOURCE_NOT_FOUND = "Resource not found";

    public static final String CODE_NOT_FOUND = "EMPLOYEE_NOT_FOUND";
    public static final String CODE_VALIDATION = "VALIDATION_ERROR";
    public static final String CODE_BUSINESS_RULE = "BUSINESS_RULE_VIOLATION";
    public static final String CODE_BAD_REQUEST = "BAD_REQUEST";
    public static final String CODE_METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
    public static final String CODE_UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";
    public static final String CODE_CONFLICT = "CONFLICT";
    public static final String CODE_INTERNAL = "INTERNAL_ERROR";

    private ErrorMessages() {
    }
}
