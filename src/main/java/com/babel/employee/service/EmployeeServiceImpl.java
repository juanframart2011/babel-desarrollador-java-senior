package com.babel.employee.service;

import com.babel.employee.constant.ErrorMessages;
import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.entity.Employee;
import com.babel.employee.exception.EmployeeNotFoundException;
import com.babel.employee.exception.InvalidRequestException;
import com.babel.employee.mapper.EmployeeMapper;
import com.babel.employee.repository.EmployeeRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default {@link EmployeeService} implementation backed by JPA.
 */
@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;
    private final AgeValidator ageValidator;

    public EmployeeServiceImpl(EmployeeRepository repository, EmployeeMapper mapper, AgeValidator ageValidator) {
        this.repository = repository;
        this.mapper = mapper;
        this.ageValidator = ageValidator;
    }

    @Override
    public List<EmployeeResponse> findAll() {
        return toResponses(repository.findAllByOrderByIdAsc());
    }

    @Override
    public EmployeeResponse findById(Long id) {
        return mapper.toResponse(getEmployee(id));
    }

    @Override
    @Transactional
    public List<EmployeeResponse> createAll(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream()
                .peek(request -> ageValidator.validate(request.age(), request.birthDate()))
                .map(mapper::toEntity)
                .collect(Collectors.toList());
        List<EmployeeResponse> created = toResponses(repository.saveAll(employees));
        LOGGER.info("Created {} employee(s)", created.size());
        return created;
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        if (request.isEmpty()) {
            throw new InvalidRequestException(ErrorMessages.EMPTY_UPDATE);
        }
        Employee employee = getEmployee(id);
        mapper.updateEntity(request, employee);
        ageValidator.validate(employee.getAge(), employee.getBirthDate());
        EmployeeResponse updated = mapper.toResponse(repository.saveAndFlush(employee));
        LOGGER.info("Updated employee {}", id);
        return updated;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(getEmployee(id));
        LOGGER.info("Deleted employee {}", id);
    }

    @Override
    public List<EmployeeResponse> searchByName(String name) {
        List<EmployeeResponse> result = toResponses(repository.searchByName(name.strip()));
        LOGGER.debug("Search returned {} employee(s)", result.size());
        return result;
    }

    private Employee getEmployee(Long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private List<EmployeeResponse> toResponses(List<Employee> employees) {
        return employees.stream().map(mapper::toResponse).collect(Collectors.toList());
    }
}
