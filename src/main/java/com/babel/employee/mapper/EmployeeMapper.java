package com.babel.employee.mapper;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.entity.Employee;
import java.util.Optional;
import java.util.function.Consumer;
import org.springframework.stereotype.Component;

/**
 * Converts between API DTOs and the {@link Employee} entity.
 */
@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFirstName(normalize(request.firstName()));
        employee.setMiddleName(normalize(request.middleName()));
        employee.setLastName(normalize(request.lastName()));
        employee.setSecondLastName(normalize(request.secondLastName()));
        employee.setAge(request.age());
        employee.setGender(request.gender());
        employee.setBirthDate(request.birthDate());
        employee.setPosition(normalize(request.position()));
        employee.setActive(Optional.ofNullable(request.active()).orElse(Boolean.TRUE));
        return employee;
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getLastName(),
                employee.getSecondLastName(),
                employee.getAge(),
                employee.getGender(),
                employee.getBirthDate(),
                employee.getPosition(),
                employee.getCreatedAt(),
                employee.getActive());
    }

    /**
     * Copies only the non-null fields of the request onto the entity (partial update).
     */
    public void updateEntity(EmployeeUpdateRequest request, Employee employee) {
        applyIfPresent(normalize(request.firstName()), employee::setFirstName);
        applyIfPresent(normalize(request.middleName()), employee::setMiddleName);
        applyIfPresent(normalize(request.lastName()), employee::setLastName);
        applyIfPresent(normalize(request.secondLastName()), employee::setSecondLastName);
        applyIfPresent(request.age(), employee::setAge);
        applyIfPresent(request.gender(), employee::setGender);
        applyIfPresent(request.birthDate(), employee::setBirthDate);
        applyIfPresent(normalize(request.position()), employee::setPosition);
        applyIfPresent(request.active(), employee::setActive);
    }

    private static <T> void applyIfPresent(T value, Consumer<T> setter) {
        Optional.ofNullable(value).ifPresent(setter);
    }

    private static String normalize(String value) {
        return Optional.ofNullable(value)
                .map(String::strip)
                .map(text -> text.replaceAll("\\s+", " "))
                .filter(text -> !text.isEmpty())
                .orElse(null);
    }
}
