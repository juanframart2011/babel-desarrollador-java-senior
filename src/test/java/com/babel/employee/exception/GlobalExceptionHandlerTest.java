package com.babel.employee.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.babel.employee.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.setMethod("GET");
        mockRequest.setRequestURI("/employees/invalid");
        request = mockRequest;
    }

    @Test
    void translatesServiceException() {
        ErrorResponse body = handler.handleServiceException(
                new BusinessRuleException("age mismatch"), request).getBody();

        assertThat(body).isNotNull();
        assertThat(body.status()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
        assertThat(body.code()).isEqualTo("BUSINESS_RULE_VIOLATION");
        assertThat(body.path()).isEqualTo("/employees/invalid");
    }

    @Test
    void translatesRequestShapeErrors() {
        assertStatus(handler.handleMissingParameter(
                new MissingServletRequestParameterException("name", "String"), request),
                HttpStatus.BAD_REQUEST);
        assertStatus(handler.handleTypeMismatch(
                new MethodArgumentTypeMismatchException("x", Long.class, "id", null,
                        new IllegalArgumentException("invalid")), request),
                HttpStatus.BAD_REQUEST);
        assertStatus(handler.handleMethodNotSupported(
                new HttpRequestMethodNotSupportedException("PATCH"), request),
                HttpStatus.METHOD_NOT_ALLOWED);
        assertStatus(handler.handleMediaType(
                new HttpMediaTypeNotSupportedException("application/xml"), request),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void translatesConflictAndUnexpectedErrors() {
        assertStatus(handler.handleOptimisticLock(
                new ObjectOptimisticLockingFailureException("Employee", new RuntimeException()), request),
                HttpStatus.CONFLICT);
        assertStatus(handler.handleDataIntegrity(
                new DataIntegrityViolationException("duplicate", new RuntimeException("constraint")), request),
                HttpStatus.CONFLICT);
        assertStatus(handler.handleUnexpected(new IllegalStateException("failure"), request),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static void assertStatus(org.springframework.http.ResponseEntity<ErrorResponse> response,
                                     HttpStatus expectedStatus) {
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(expectedStatus.value());
    }
}
