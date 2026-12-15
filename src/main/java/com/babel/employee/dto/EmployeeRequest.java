package com.babel.employee.dto;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.constant.ValidationConstants;
import com.babel.employee.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload used to create an employee.
 */
@Schema(name = "EmployeeRequest", description = "Data required to register an employee")
public record EmployeeRequest(

        @Schema(description = "First name", example = "Juan", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = ValidationConstants.NAME_REQUIRED)
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String firstName,

        @Schema(description = "Middle name", example = "Carlos")
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String middleName,

        @Schema(description = "Paternal last name", example = "Pérez", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = ValidationConstants.NAME_REQUIRED)
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String lastName,

        @Schema(description = "Maternal last name", example = "López")
        @Size(max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String secondLastName,

        @Schema(description = "Age in years, must match the birth date", example = "35",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Min(value = ValidationConstants.MIN_AGE, message = ValidationConstants.AGE_RANGE)
        @Max(value = ValidationConstants.MAX_AGE, message = ValidationConstants.AGE_RANGE)
        Integer age,

        @Schema(description = "Gender", example = "MALE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Gender gender,

        @Schema(description = "Birth date (dd-MM-yyyy)", example = "15-03-1990", type = "string",
                pattern = "^\\d{2}-\\d{2}-\\d{4}$", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Past(message = ValidationConstants.BIRTH_DATE_PAST)
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = ApiConstants.DATE_PATTERN)
        LocalDate birthDate,

        @Schema(description = "Job position", example = "Software Engineer", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = ValidationConstants.POSITION_MAX_LENGTH)
        String position,

        @Schema(description = "Active flag, defaults to true", example = "true")
        Boolean active) {
}
