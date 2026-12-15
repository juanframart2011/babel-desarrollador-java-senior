package com.babel.employee.dto;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.constant.ValidationConstants;
import com.babel.employee.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Stream;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload used to update an employee. Every field is optional: only the fields present are updated.
 */
@Schema(name = "EmployeeUpdateRequest", description = "Fields to update; omitted fields keep their current value")
public record EmployeeUpdateRequest(

        @Schema(example = "Juan")
        @Size(min = 1, max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String firstName,

        @Schema(example = "Carlos")
        @Size(min = 1, max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String middleName,

        @Schema(example = "Pérez")
        @Size(min = 1, max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String lastName,

        @Schema(example = "López")
        @Size(min = 1, max = ValidationConstants.NAME_MAX_LENGTH)
        @Pattern(regexp = ValidationConstants.NAME_REGEX, message = ValidationConstants.NAME_INVALID)
        String secondLastName,

        @Schema(example = "36")
        @Min(value = ValidationConstants.MIN_AGE, message = ValidationConstants.AGE_RANGE)
        @Max(value = ValidationConstants.MAX_AGE, message = ValidationConstants.AGE_RANGE)
        Integer age,

        @Schema(example = "MALE")
        Gender gender,

        @Schema(description = "Birth date (dd-MM-yyyy)", example = "15-03-1990", type = "string",
                pattern = "^\\d{2}-\\d{2}-\\d{4}$")
        @Past(message = ValidationConstants.BIRTH_DATE_PAST)
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = ApiConstants.DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Tech Lead")
        @Size(min = 1, max = ValidationConstants.POSITION_MAX_LENGTH)
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String position,

        @Schema(example = "false")
        Boolean active) {

    /**
     * @return {@code true} when no field was provided
     */
    @JsonIgnore
    public boolean isEmpty() {
        return Stream.of(firstName, middleName, lastName, secondLastName, age, gender, birthDate, position, active)
                .allMatch(Objects::isNull);
    }
}
