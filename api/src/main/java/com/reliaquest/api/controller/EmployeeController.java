package com.reliaquest.api.controller;

import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.dto.response.EmployeeResponse;
import com.reliaquest.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<EmployeeResponse, CreateEmployeeRequest> {

    private final EmployeeService service;

    @Override
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        log.debug("Received GET request to get all employees");
        return service.getAllEmployees();
    }

    @Override
    public ResponseEntity<List<EmployeeResponse>> getEmployeesByNameSearch(String searchString) {
        log.debug("Received GET request to search : {}", searchString);
        return service.getEmployeesByNameSearch(searchString);
    }

    @Override
    public ResponseEntity<EmployeeResponse> getEmployeeById(String id) {
        log.debug("Received GET request to get Employee with an id {}", id);
        return service.getEmployeeById(id);
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.debug("Received GET request to get the Highest Salary");
        return service.getHighestSalaryOfEmployees();
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.debug("Received GET request to get the Name of Top 10 Highest Earning Employees");
        return service.getTopTenHighestEarningEmployeeNames();
    }

    @Override
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid CreateEmployeeRequest request) {
        log.debug("Received POST request to create an employee {}", request);
        return service.createEmployee(request);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.debug("Received DELETE request to delete an id {}", id);
        String deletedEmployeeById = service.deleteEmployeeById(UUID.fromString(id));

        if (deletedEmployeeById != null) {
            return ResponseEntity.ok(deletedEmployeeById);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee with id " + id + " not found");
        }
    }
}