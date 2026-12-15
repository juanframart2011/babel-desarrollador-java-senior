package com.babel.employee.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.entity.Employee;
import com.babel.employee.entity.Gender;
import com.babel.employee.support.EmployeeTestData;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    @DisplayName("toEntity copies every field, trims text and defaults active to true")
    void toEntityMapsFieldsAndDefaultsActive() {
        EmployeeRequest request = new EmployeeRequest("  Juan  ", " ", "Pérez   López", null, 36, Gender.MALE,
                EmployeeTestData.BIRTH_DATE, " Software   Engineer ", null);

        Employee employee = mapper.toEntity(request);

        assertThat(employee.getId()).isNull();
        assertThat(employee.getFirstName()).isEqualTo("Juan");
        assertThat(employee.getMiddleName()).isNull();
        assertThat(employee.getLastName()).isEqualTo("Pérez López");
        assertThat(employee.getSecondLastName()).isNull();
        assertThat(employee.getAge()).isEqualTo(36);
        assertThat(employee.getGender()).isEqualTo(Gender.MALE);
        assertThat(employee.getBirthDate()).isEqualTo(EmployeeTestData.BIRTH_DATE);
        assertThat(employee.getPosition()).isEqualTo("Software Engineer");
        assertThat(employee.getActive()).isTrue();
    }

    @Test
    @DisplayName("toEntity keeps an explicit inactive flag")
    void toEntityKeepsInactiveFlag() {
        EmployeeRequest request = new EmployeeRequest("Ana", null, "Ruiz", null, 30, Gender.FEMALE,
                LocalDate.of(1996, 1, 1), "QA", Boolean.FALSE);

        assertThat(mapper.toEntity(request).getActive()).isFalse();
    }

    @Test
    @DisplayName("toResponse exposes the entity data")
    void toResponseMapsEntity() {
        EmployeeResponse response = mapper.toResponse(EmployeeTestData.employee(7L));

        assertThat(response).isEqualTo(EmployeeTestData.response(7L));
    }

    @Test
    @DisplayName("updateEntity only overwrites the fields present in the request")
    void updateEntityAppliesOnlyProvidedFields() {
        Employee employee = EmployeeTestData.employee(1L);
        EmployeeUpdateRequest request = new EmployeeUpdateRequest(null, null, " Gómez ", null, null, Gender.FEMALE,
                null, "Tech Lead", Boolean.FALSE);

        mapper.updateEntity(request, employee);

        assertThat(employee.getFirstName()).isEqualTo("Juan");
        assertThat(employee.getMiddleName()).isEqualTo("Carlos");
        assertThat(employee.getLastName()).isEqualTo("Gómez");
        assertThat(employee.getSecondLastName()).isEqualTo("López");
        assertThat(employee.getAge()).isEqualTo(EmployeeTestData.AGE);
        assertThat(employee.getGender()).isEqualTo(Gender.FEMALE);
        assertThat(employee.getBirthDate()).isEqualTo(EmployeeTestData.BIRTH_DATE);
        assertThat(employee.getPosition()).isEqualTo("Tech Lead");
        assertThat(employee.getActive()).isFalse();
    }

    @Test
    @DisplayName("updateEntity can change every field")
    void updateEntityAppliesAllFields() {
        Employee employee = EmployeeTestData.employee(1L);
        LocalDate newBirthDate = LocalDate.of(1995, 6, 1);
        EmployeeUpdateRequest request = new EmployeeUpdateRequest("Luis", "Miguel", "Soto", "Vega", 31,
                Gender.MALE, newBirthDate, "Architect", Boolean.TRUE);

        mapper.updateEntity(request, employee);

        assertThat(employee.getFirstName()).isEqualTo("Luis");
        assertThat(employee.getMiddleName()).isEqualTo("Miguel");
        assertThat(employee.getLastName()).isEqualTo("Soto");
        assertThat(employee.getSecondLastName()).isEqualTo("Vega");
        assertThat(employee.getAge()).isEqualTo(31);
        assertThat(employee.getBirthDate()).isEqualTo(newBirthDate);
        assertThat(employee.getPosition()).isEqualTo("Architect");
    }
}
