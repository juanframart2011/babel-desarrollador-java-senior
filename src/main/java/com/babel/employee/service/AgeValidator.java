package com.babel.employee.service;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.constant.ErrorMessages;
import com.babel.employee.exception.BusinessRuleException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

/**
 * Business rule: the declared age must be consistent with the birth date.
 */
@Component
public class AgeValidator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(ApiConstants.DATE_PATTERN);

    private final Clock clock;

    public AgeValidator(Clock clock) {
        this.clock = clock;
    }

    public int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now(clock)).getYears();
    }

    /**
     * @throws BusinessRuleException when the age does not correspond to the birth date
     */
    public void validate(Integer age, LocalDate birthDate) {
        int expectedAge = calculateAge(birthDate);
        if (age == null || age != expectedAge) {
            throw new BusinessRuleException(String.format(ErrorMessages.AGE_MISMATCH,
                    age, birthDate.format(DATE_FORMATTER), expectedAge));
        }
    }
}
