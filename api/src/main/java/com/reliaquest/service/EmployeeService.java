package com.reliaquest.service;

import static java.util.Objects.requireNonNull;

import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.dto.request.DeleteEmployeeRequest;
import com.reliaquest.api.dto.response.EmployeeResponse;
import com.reliaquest.api.dto.response.MockResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";
    private static final String BY_ID_URL = "http://localhost:8112/api/v1/employee/{id}";
    private static final String PATTERN = "\\s+";
    private static final int MAX_SIZE = 10;

    private final RestTemplate restTemplate;

    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        ResponseEntity<MockResponse<EmployeeResponse[]>> response =
                restTemplate.exchange(BASE_URL, HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        List<EmployeeResponse> employees =
                Arrays.asList(requireNonNull(response.getBody()).getData());

        log.debug("GET Response : all employees {}", employees);
        return ResponseEntity.ok(employees);
    }

    public ResponseEntity<List<EmployeeResponse>> getEmployeesByNameSearch(String searchString) {
        List<EmployeeResponse> employeeResponses = getAllEmployees().getBody();

        if (employeeResponses == null || searchString == null || searchString.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        String search = searchString.trim().toLowerCase();

        // Filter employees whose name contains the search string
        List<EmployeeResponse> filtered = employeeResponses.stream()
                .filter(response -> {
                    String empName = response.getEmployeeName();
                    if (empName == null) return false;

                    // Split full name into words to handle first, last, or middle names
                    return Arrays.stream(empName.toLowerCase().split(PATTERN)).anyMatch(word -> word.contains(search));
                })
                .collect(Collectors.toList());

        log.debug("GET Response with input {}, result {}", searchString, filtered);
        return ResponseEntity.ok(filtered);
    }

    public ResponseEntity<EmployeeResponse> getEmployeeById(String id) {
        String url = BY_ID_URL.replace("{id}", id);
        ResponseEntity<MockResponse<EmployeeResponse>> response =
                restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<>() {});

        EmployeeResponse employeeResponse = requireNonNull(response.getBody()).getData();

        log.debug("GET Response for an id {}", employeeResponse);
        return ResponseEntity.ok(employeeResponse);
    }

    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        ResponseEntity<List<EmployeeResponse>> employeeResponses = getAllEmployees();
        List<EmployeeResponse> employees = employeeResponses.getBody();

        if (employees == null || employees.isEmpty()) {
            return ResponseEntity.ok(0);
        }

        int highestSalary = employeeResponses.getBody().stream()
                .map(EmployeeResponse::getEmployeeSalary)
                .max(Integer::compareTo)
                .orElse(0);

        log.debug("GET Response with the Highest Salary {}", highestSalary);
        return ResponseEntity.ok(highestSalary);
    }

    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        ResponseEntity<List<EmployeeResponse>> employeeResponses = getAllEmployees();
        List<EmployeeResponse> employees = employeeResponses.getBody();

        if (employees == null || employees.isEmpty()) {
            return ResponseEntity.ok(null);
        }

        List<String> highestEarnersEmployees = employees.stream()
                .sorted(Comparator.comparing(EmployeeResponse::getEmployeeSalary)
                        .reversed())
                .limit(MAX_SIZE)
                .map(EmployeeResponse::getEmployeeName)
                .collect(Collectors.toList());

        log.debug("GET Response with the Name of Top 10 Highest Earners Employees {}", highestEarnersEmployees);
        return ResponseEntity.ok(highestEarnersEmployees);
    }

    public ResponseEntity<EmployeeResponse> createEmployee(@RequestBody CreateEmployeeRequest request) {
        HttpEntity<CreateEmployeeRequest> employeeRequest = new HttpEntity<>(request);
        ResponseEntity<MockResponse<EmployeeResponse>> response = restTemplate.exchange(
                BASE_URL, HttpMethod.POST, employeeRequest, new ParameterizedTypeReference<>() {});
        EmployeeResponse employeeResponse = requireNonNull(response.getBody()).getData();

        log.debug("POST Response : created an employee {}", employeeResponse);
        return ResponseEntity.ok(employeeResponse);
    }

    public String deleteEmployeeById(UUID id) {
        EmployeeResponse employeeResponse = getEmployeeById(id.toString()).getBody();
        if (employeeResponse == null || employeeResponse.getEmployeeName() == null) {
            return null;
        }

        DeleteEmployeeRequest deleteEmployeeRequest = new DeleteEmployeeRequest();
        deleteEmployeeRequest.setName(employeeResponse.getEmployeeName());

        HttpEntity<DeleteEmployeeRequest> request = new HttpEntity<>(deleteEmployeeRequest);
        ResponseEntity<MockResponse<Boolean>> response =
                restTemplate.exchange(BASE_URL, HttpMethod.DELETE, request, new ParameterizedTypeReference<>() {});

        if (response.getBody() != null && Boolean.TRUE.equals(response.getBody().getData())) {
            log.debug(
                    "DELETE Response : deleted an employee with an id {} and name {} ",
                    id,
                    employeeResponse.getEmployeeName());
            return employeeResponse.getEmployeeName();
        } else {
            return null;
        }
    }
}