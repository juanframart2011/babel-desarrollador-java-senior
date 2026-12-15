package com.babel.employee.support;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.entity.Employee;
import com.babel.employee.entity.Gender;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Test fixtures shared by the test classes.
 */
public final class EmployeeTestData {

    public static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    public static final LocalDate BIRTH_DATE = LocalDate.of(1990, 3, 15);
    public static final int AGE = 36;
    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 15, 9, 30, 0);

    private EmployeeTestData() {
    }

    public static EmployeeRequest request() {
        return new EmployeeRequest("Juan", "Carlos", "Pérez", "López", AGE, Gender.MALE, BIRTH_DATE,
                "Software Engineer", null);
    }

    public static EmployeeRequest request(String firstName, int age, LocalDate birthDate) {
        return new EmployeeRequest(firstName, null, "Pérez", null, age, Gender.FEMALE, birthDate,
                "Analyst", Boolean.TRUE);
    }

    public static EmployeeUpdateRequest emptyUpdate() {
        return new EmployeeUpdateRequest(null, null, null, null, null, null, null, null, null);
    }

    public static EmployeeUpdateRequest positionUpdate(String position) {
        return new EmployeeUpdateRequest(null, null, null, null, null, null, null, position, null);
    }

    public static Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Juan");
        employee.setMiddleName("Carlos");
        employee.setLastName("Pérez");
        employee.setSecondLastName("López");
        employee.setAge(AGE);
        employee.setGender(Gender.MALE);
        employee.setBirthDate(BIRTH_DATE);
        employee.setPosition("Software Engineer");
        employee.setActive(Boolean.TRUE);
        employee.setCreatedAt(CREATED_AT);
        employee.setVersion(0L);
        return employee;
    }

    public static EmployeeResponse response(Long id) {
        return new EmployeeResponse(id, "Juan", "Carlos", "Pérez", "López", AGE, Gender.MALE, BIRTH_DATE,
                "Software Engineer", CREATED_AT, Boolean.TRUE);
    }
}
