package com.babel.employee.dto;

import com.babel.employee.constant.ApiConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Uniform error body returned by every failing request.
 */
@Schema(name = "ErrorResponse", description = "Error details")
public record ErrorResponse(

        @Schema(example = "15-12-2026 09:30:00", type = "string")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = ApiConstants.DATE_TIME_PATTERN)
        LocalDateTime timestamp,

        @Schema(example = "404")
        int status,

        @Schema(example = "EMPLOYEE_NOT_FOUND")
        String code,

        @Schema(example = "Employee with id 99 was not found")
        String message,

        @Schema(example = "/employees/99")
        String path,

        @Schema(example = "5f0c6c1e-8a3e-4c55-a0a1-0d4b3c1f9e2a")
        String correlationId,

        @Schema(description = "Field level errors, if any")
        List<FieldError> errors) {

    /**
     * Validation error of a single field.
     */
    @Schema(name = "FieldError")
    public record FieldError(
            @Schema(example = "firstName") String field,
            @Schema(example = "must not be blank") String message) {
    }
}
