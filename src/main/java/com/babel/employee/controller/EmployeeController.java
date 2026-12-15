package com.babel.employee.controller;

import com.babel.employee.constant.ApiConstants;
import com.babel.employee.constant.ValidationConstants;
import com.babel.employee.dto.EmployeeRequest;
import com.babel.employee.dto.EmployeeResponse;
import com.babel.employee.dto.EmployeeUpdateRequest;
import com.babel.employee.dto.ErrorResponse;
import com.babel.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints of the Employee resource.
 */
@Validated
@RestController
@RequestMapping(value = ApiConstants.EMPLOYEES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Employees", description = "Employee management operations")
@ApiResponse(responseCode = "500", description = "Unexpected error",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @Operation(summary = "List all employees")
    @ApiResponse(responseCode = "200", description = "Employees found")
    public ResponseEntity<List<EmployeeResponse>> findAll() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    @GetMapping(ApiConstants.ID_PATH)
    @Operation(summary = "Get an employee by id")
    @ApiResponse(responseCode = "200", description = "Employee found")
    @ApiResponse(responseCode = "400", description = "Invalid id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EmployeeResponse> findById(
            @Parameter(description = "Employee id", example = "1") @PathVariable @Positive Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create one or several employees",
            description = "Accepts a single employee object or an array of employees (max "
                    + ApiConstants.MAX_EMPLOYEES_PER_REQUEST + "). The operation is atomic.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeRequest.class))))
    @ApiResponse(responseCode = "201", description = "Employees created")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<EmployeeResponse>> create(
            @RequestBody
            @NotEmpty
            @Size(max = ApiConstants.MAX_EMPLOYEES_PER_REQUEST)
            List<@Valid EmployeeRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createAll(requests));
    }

    @PutMapping(value = ApiConstants.ID_PATH, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update all or some fields of an employee")
    @ApiResponse(responseCode = "200", description = "Employee updated")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Concurrent modification",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EmployeeResponse> update(
            @Parameter(description = "Employee id", example = "1") @PathVariable @Positive Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {
        return ResponseEntity.ok(employeeService.update(id, request));
    }

    @DeleteMapping(ApiConstants.ID_PATH)
    @Operation(summary = "Delete an employee by id")
    @ApiResponse(responseCode = "204", description = "Employee deleted")
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(
            @Parameter(description = "Employee id", example = "1") @PathVariable @Positive Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(ApiConstants.SEARCH_PATH)
    @Operation(summary = "Search employees by name (partial, case and accent insensitive)")
    @ApiResponse(responseCode = "200", description = "Search result, possibly empty")
    @ApiResponse(responseCode = "400", description = "Invalid search term",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<EmployeeResponse>> search(
            @Parameter(description = "Full or partial name", example = "jua")
            @RequestParam(ApiConstants.NAME_PARAM)
            @NotBlank
            @Size(max = ValidationConstants.SEARCH_MAX_LENGTH) String name) {
        return ResponseEntity.ok(employeeService.searchByName(name));
    }
}
