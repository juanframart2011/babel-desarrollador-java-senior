package com.babel.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.entity.Employee;
import com.babel.employee.exception.BusinessRuleException;
import com.babel.employee.exception.EmployeeNotFoundException;
import com.babel.employee.exception.InvalidRequestException;
import com.babel.employee.mapper.EmployeeMapper;
import com.babel.employee.repository.EmployeeRepository;
import com.babel.employee.support.EmployeeTestData;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @Mock
    private AgeValidator ageValidator;

    @Spy
    private EmployeeMapper mapper;

    @Captor
    private ArgumentCaptor<List<Employee>> employeesCaptor;

    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EmployeeServiceImpl(repository, mapper, ageValidator);
    }

    @Nested
    @DisplayName("findAll / findById")
    class Read {

        @Test
        void findAllReturnsMappedEmployees() {
            given(repository.findAllByOrderByIdAsc())
                    .willReturn(List.of(EmployeeTestData.employee(1L), EmployeeTestData.employee(2L)));

            List<EmployeeResponse> result = service.findAll();

            assertThat(result).extracting(EmployeeResponse::id).containsExactly(1L, 2L);
        }

        @Test
        void findAllReturnsEmptyList() {
            given(repository.findAllByOrderByIdAsc()).willReturn(List.of());

            assertThat(service.findAll()).isEmpty();
        }

        @Test
        void findByIdReturnsEmployee() {
            given(repository.findById(1L)).willReturn(Optional.of(EmployeeTestData.employee(1L)));

            assertThat(service.findById(1L)).isEqualTo(EmployeeTestData.response(1L));
        }

        @Test
        void findByIdThrowsWhenMissing() {
            given(repository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(99L))
                    .isInstanceOf(EmployeeNotFoundException.class)
                    .hasMessage("Employee with id 99 was not found");
        }
    }

    @Nested
    @DisplayName("createAll")
    class Create {

        @Test
        void createsEveryEmployeeInOneBatch() {
            EmployeeRequest first = EmployeeTestData.request();
            EmployeeRequest second = EmployeeTestData.request(
                    "Ana", EmployeeTestData.AGE + 1, EmployeeTestData.BIRTH_DATE.minusYears(1));
            given(repository.saveAll(anyList()))
                    .willReturn(List.of(EmployeeTestData.employee(1L), EmployeeTestData.employee(2L)));

            List<EmployeeResponse> result = service.createAll(List.of(first, second));

            verify(repository).saveAll(employeesCaptor.capture());
            assertThat(employeesCaptor.getValue()).extracting(Employee::getFirstName).containsExactly("Juan", "Ana");
            assertThat(result).hasSize(2);
            verify(ageValidator).validate(first.age(), first.birthDate());
            verify(ageValidator).validate(second.age(), second.birthDate());
        }

        @Test
        void doesNotPersistAnythingWhenOneEmployeeBreaksABusinessRule() {
            EmployeeRequest invalid = EmployeeTestData.request("Ana", 50, EmployeeTestData.BIRTH_DATE);
            willDoNothing().given(ageValidator).validate(EmployeeTestData.AGE, EmployeeTestData.BIRTH_DATE);
            willThrow(new BusinessRuleException("age mismatch")).given(ageValidator).validate(50,
                    EmployeeTestData.BIRTH_DATE);

            assertThatThrownBy(() -> service.createAll(List.of(EmployeeTestData.request(), invalid)))
                    .isInstanceOf(BusinessRuleException.class);
            verify(repository, never()).saveAll(anyList());
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        void updatesOnlyProvidedFields() {
            Employee stored = EmployeeTestData.employee(1L);
            given(repository.findById(1L)).willReturn(Optional.of(stored));
            given(repository.saveAndFlush(stored)).willReturn(stored);

            EmployeeResponse result = service.update(1L, EmployeeTestData.positionUpdate("Tech Lead"));

            assertThat(result.position()).isEqualTo("Tech Lead");
            assertThat(result.firstName()).isEqualTo("Juan");
            verify(ageValidator).validate(stored.getAge(), stored.getBirthDate());
        }

        @Test
        void rejectsEmptyUpdate() {
            assertThatThrownBy(() -> service.update(1L, EmployeeTestData.emptyUpdate()))
                    .isInstanceOf(InvalidRequestException.class);
            verifyNoInteractions(repository);
        }

        @Test
        void throwsWhenEmployeeDoesNotExist() {
            given(repository.findById(5L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.update(5L, EmployeeTestData.positionUpdate("QA")))
                    .isInstanceOf(EmployeeNotFoundException.class);
            verify(repository, never()).saveAndFlush(any());
        }

        @Test
        void doesNotSaveWhenResultingAgeIsInconsistent() {
            Employee stored = EmployeeTestData.employee(1L);
            given(repository.findById(1L)).willReturn(Optional.of(stored));
            willThrow(new BusinessRuleException("age mismatch")).given(ageValidator).validate(any(), any());

            assertThatThrownBy(() -> service.update(1L, EmployeeTestData.positionUpdate("QA")))
                    .isInstanceOf(BusinessRuleException.class);
            verify(repository, never()).saveAndFlush(any());
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        void deletesExistingEmployee() {
            Employee stored = EmployeeTestData.employee(3L);
            given(repository.findById(3L)).willReturn(Optional.of(stored));

            service.delete(3L);

            verify(repository).delete(stored);
        }

        @Test
        void throwsWhenEmployeeDoesNotExist() {
            given(repository.findById(3L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(3L)).isInstanceOf(EmployeeNotFoundException.class);
            verify(repository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("searchByName")
    class Search {

        @Test
        void searchesWithTrimmedTerm() {
            given(repository.searchByName("jua")).willReturn(List.of(EmployeeTestData.employee(1L)));

            List<EmployeeResponse> result = service.searchByName("  jua ");

            assertThat(result).extracting(EmployeeResponse::firstName).containsExactly("Juan");
        }
    }
}
