package com.babel.employee.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.service.EmployeeService;
import com.babel.employee.support.EmployeeTestData;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService service;

    private EmployeeController controller;

    @BeforeEach
    void setUp() {
        controller = new EmployeeController(service);
    }

    @Test
    void exposesReadEndpoints() {
        EmployeeResponse response = EmployeeTestData.response(1L);
        given(service.findAll()).willReturn(List.of(response));
        given(service.findById(1L)).willReturn(response);
        given(service.searchByName("jua")).willReturn(List.of(response));

        assertThat(controller.findAll().getBody()).containsExactly(response);
        assertThat(controller.findById(1L).getBody()).isEqualTo(response);
        assertThat(controller.search("jua").getBody()).containsExactly(response);
    }

    @Test
    void exposesWriteEndpoints() {
        EmployeeRequest request = EmployeeTestData.request();
        EmployeeUpdateRequest update = EmployeeTestData.positionUpdate("Tech Lead");
        EmployeeResponse response = EmployeeTestData.response(1L);
        given(service.createAll(List.of(request))).willReturn(List.of(response));
        given(service.update(1L, update)).willReturn(response);

        assertThat(controller.create(List.of(request)).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.update(1L, update).getBody()).isEqualTo(response);
        assertThat(controller.delete(1L).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        verify(service).delete(1L);
    }
}
