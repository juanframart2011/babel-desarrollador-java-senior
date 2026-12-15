package com.babel.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.babel.employee.exception.BusinessRuleException;
import com.babel.employee.support.EmployeeTestData;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AgeValidatorTest {

    private final AgeValidator validator = new AgeValidator(Clock.fixed(
            EmployeeTestData.TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @ParameterizedTest(name = "born {0} -> {1} years")
    @CsvSource({
            "1990-03-15, 36",
            "1990-12-15, 36",
            "1990-12-16, 35",
            "2008-12-15, 18"
    })
    void calculatesAgeFromBirthDate(LocalDate birthDate, int expectedAge) {
        assertThat(validator.calculateAge(birthDate)).isEqualTo(expectedAge);
    }

    @Test
    void acceptsConsistentAge() {
        assertThatCode(() -> validator.validate(EmployeeTestData.AGE, EmployeeTestData.BIRTH_DATE))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsAgeThatDoesNotMatchBirthDate() {
        assertThatThrownBy(() -> validator.validate(40, EmployeeTestData.BIRTH_DATE))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Age 40 does not match the birth date 15-03-1990 (expected 36)");
    }

    @Test
    void rejectsMissingAge() {
        assertThatThrownBy(() -> validator.validate(null, EmployeeTestData.BIRTH_DATE))
                .isInstanceOf(BusinessRuleException.class);
    }
}
