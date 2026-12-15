package com.babel.employee.exception;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.constant.ErrorMessages;
import com.babel.employee.dto.ErrorResponse;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Translates exceptions into {@link ErrorResponse} bodies with the proper HTTP status.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String PATH_SEPARATOR = ".";

    @ExceptionHandler(EmployeeServiceException.class)
    public ResponseEntity<ErrorResponse> handleServiceException(EmployeeServiceException ex,
                                                                HttpServletRequest request) {
        LOGGER.warn("Request rejected [{}]: {}", ex.getCode(), ex.getMessage());
        return build(ex.getStatus(), ex.getCode(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
                                                              HttpServletRequest request) {
        List<ErrorResponse.FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
                .sorted(Comparator.comparing(ErrorResponse.FieldError::field))
                .collect(Collectors.toList());
        return validationError(request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex,
                                                                   HttpServletRequest request) {
        List<ErrorResponse.FieldError> errors = ex.getConstraintViolations().stream()
                .map(violation -> new ErrorResponse.FieldError(fieldName(violation), violation.getMessage()))
                .sorted(Comparator.comparing(ErrorResponse.FieldError::field))
                .collect(Collectors.toList());
        return validationError(request, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex,
                                                           HttpServletRequest request) {
        LOGGER.warn("Malformed request: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.CODE_BAD_REQUEST, ErrorMessages.MALFORMED_REQUEST,
                request, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        String message = String.format(ErrorMessages.INVALID_PARAMETER, ex.getValue(), ex.getName());
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.CODE_BAD_REQUEST, message, request, List.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex,
                                                                HttpServletRequest request) {
        String message = String.format(ErrorMessages.MISSING_PARAMETER, ex.getParameterName());
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.CODE_BAD_REQUEST, message, request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        String message = String.format(ErrorMessages.METHOD_NOT_ALLOWED, ex.getMethod());
        return build(HttpStatus.METHOD_NOT_ALLOWED, ErrorMessages.CODE_METHOD_NOT_ALLOWED, message, request,
                List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex,
                                                         HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ErrorMessages.CODE_UNSUPPORTED_MEDIA_TYPE,
                ErrorMessages.UNSUPPORTED_MEDIA_TYPE, request, List.of());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(ObjectOptimisticLockingFailureException ex,
                                                              HttpServletRequest request) {
        LOGGER.warn("Concurrent modification detected: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ErrorMessages.CODE_CONFLICT, ErrorMessages.CONCURRENT_MODIFICATION,
                request, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex,
                                                             HttpServletRequest request) {
        LOGGER.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, ErrorMessages.CODE_CONFLICT, ErrorMessages.DATA_INTEGRITY, request,
                List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        LOGGER.error("Unexpected error processing {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.CODE_INTERNAL, ErrorMessages.UNEXPECTED_ERROR,
                request, List.of());
    }

    private ResponseEntity<ErrorResponse> validationError(HttpServletRequest request,
                                                          List<ErrorResponse.FieldError> errors) {
        LOGGER.warn("Validation failed: {}", errors);
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.CODE_VALIDATION, ErrorMessages.VALIDATION_FAILED, request,
                errors);
    }

    private static ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message,
                                                       HttpServletRequest request,
                                                       List<ErrorResponse.FieldError> errors) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), code, message,
                request.getRequestURI(), MDC.get(ApiConstants.CORRELATION_ID_MDC_KEY),
                errors.isEmpty() ? null : errors);
        return ResponseEntity.status(status).body(body);
    }

    /**
     * Removes the method name from the violation path ("create.requests[0].firstName" -> "requests[0].firstName").
     */
    private static String fieldName(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString().replace(".<list element>", "");
        int separator = path.indexOf(PATH_SEPARATOR);
        return separator < 0 ? path : path.substring(separator + 1);
    }
}
