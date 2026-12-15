package com.babel.employee.dto;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee representation returned by the API.
 */
@Schema(name = "EmployeeResponse", description = "Employee details")
public record EmployeeResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "Juan")
        String firstName,

        @Schema(example = "Carlos")
        String middleName,

        @Schema(example = "Pérez")
        String lastName,

        @Schema(example = "López")
        String secondLastName,

        @Schema(example = "35")
        Integer age,

        @Schema(example = "MALE")
        Gender gender,

        @Schema(example = "15-03-1990", type = "string")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = ApiConstants.DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Software Engineer")
        String position,

        @Schema(description = "Registration timestamp (dd-MM-yyyy HH:mm:ss)", example = "15-12-2026 09:30:00",
                type = "string")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = ApiConstants.DATE_TIME_PATTERN)
        LocalDateTime createdAt,

        @Schema(example = "true")
        Boolean active) {
}
