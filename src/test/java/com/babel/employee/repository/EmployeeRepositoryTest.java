package com.babel.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.babel.employee.entity.Employee;
import com.babel.employee.support.EmployeeTestData;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.saveAll(List.of(
                employee("Juan", "Carlos", "Pérez", "López"),
                employee("María", null, "Juárez", "Soto"),
                employee("Pedro", null, "Ramírez", null)));
    }

    @ParameterizedTest(name = "\"{0}\" matches {1} employee(s)")
    @CsvSource({
            "jua, 2",
            "JUAN, 1",
            "carlos, 1",
            "pérez lópez, 1",
            "juan pérez, 1",
            "ramírez, 1",
            "xyz, 0"
    })
    void searchesByPartialNameIgnoringCase(String term, int expectedMatches) {
        assertThat(repository.searchByName(term)).hasSize(expectedMatches);
    }

    @Test
    void storesCreationTimestampAndVersion() {
        List<Employee> employees = repository.findAllByOrderByIdAsc();

        assertThat(employees).hasSize(3)
                .allSatisfy(employee -> {
                    assertThat(employee.getCreatedAt()).isNotNull();
                    assertThat(employee.getVersion()).isZero();
                });
        assertThat(employees).extracting(Employee::getFirstName).containsExactly("Juan", "María", "Pedro");
    }

    private static Employee employee(String firstName, String middleName, String lastName, String secondLastName) {
        Employee employee = EmployeeTestData.employee(null);
        employee.setVersion(null);
        employee.setCreatedAt(null);
        employee.setFirstName(firstName);
        employee.setMiddleName(middleName);
        employee.setLastName(lastName);
        employee.setSecondLastName(secondLastName);
        return employee;
    }
}
