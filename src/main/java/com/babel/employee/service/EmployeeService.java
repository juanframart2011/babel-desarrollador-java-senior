package com.babel.employee.service;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import java.util.List;

/**
 * Employee use cases.
 */
public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(Long id);

    /**
     * Creates every employee in a single transaction: either all of them are stored or none.
     */
    List<EmployeeResponse> createAll(List<EmployeeRequest> requests);

    EmployeeResponse update(Long id, EmployeeUpdateRequest request);

    void delete(Long id);

    List<EmployeeResponse> searchByName(String name);
}
