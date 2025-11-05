package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.dto.response.EmployeeResponse;
import com.reliaquest.service.EmployeeService;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    private static final String ID = "51834f98-3382-452f-961b-7c2989a96125";

    private static final String NAME = "name";

    private static final int SALARY = 12335;

    private static final int AGE = 27;

    private static final String TITLE = "title";

    private static final String EMAIL = "mockTest@reliaQuest.com";

    @Mock
    private EmployeeService service;

    @InjectMocks
    private EmployeeController controller;

    @Test
    void testGetAllEmployees_shouldReturnAllEmployees() {
        List<EmployeeResponse> mockEmployeeList = Collections.singletonList(mockEmployee());
        when(service.getAllEmployees()).thenReturn(ResponseEntity.ok(mockEmployeeList));

        ResponseEntity<List<EmployeeResponse>> actual = controller.getAllEmployees();

        assertNotNull(actual.getBody());
    }

    @Test
    void testGetEmployeeById_shouldReturnAnEmployeeById() {
        ArgumentCaptor<String> idCaptor = ArgumentCaptor.forClass(String.class);
        when(service.getEmployeeById(idCaptor.capture())).thenReturn(ResponseEntity.ok(mockEmployee()));

        controller.getEmployeeById(ID);

        assertEquals(ID, idCaptor.getValue());
    }

    @Test
    void testCreateEmployee_shouldCreateAnEmployee() {
        ArgumentCaptor<CreateEmployeeRequest> captor = ArgumentCaptor.forClass(CreateEmployeeRequest.class);
        when(service.createEmployee(captor.capture())).thenReturn(ResponseEntity.ok(mockEmployee()));

        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name(NAME)
                .salary(SALARY)
                .age(AGE)
                .title(TITLE)
                .build();
        controller.createEmployee(request);

        CreateEmployeeRequest expected = CreateEmployeeRequest.builder()
                .name(NAME)
                .salary(SALARY)
                .age(AGE)
                .title(TITLE)
                .build();
        assertEquals(expected, captor.getValue());
    }

    @Test
    void testGetHighestSalaryOfEmployees_shouldReturnHighestSalaryOfEmployees() {
        when(service.getHighestSalaryOfEmployees()).thenReturn(ResponseEntity.ok(SALARY));

        ResponseEntity<Integer> actual = controller.getHighestSalaryOfEmployees();

        assertEquals(SALARY, actual.getBody());
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_shouldReturnTopTenHighestEarningEmployeeNames() {
        when(service.getTopTenHighestEarningEmployeeNames()).thenReturn(ResponseEntity.ok(List.of(NAME, NAME)));

        ResponseEntity<List<String>> actual = controller.getTopTenHighestEarningEmployeeNames();

        assertNotNull(actual.getBody());
        assertTrue(actual.getBody().contains(NAME));
    }

    @Test
    void testGetEmployeesByNameSearch_shouldReturnEmployeesByNameSearch() {
        when(service.getEmployeesByNameSearch(NAME)).thenReturn(ResponseEntity.ok(List.of(mockEmployee())));
        ResponseEntity<List<EmployeeResponse>> actual = controller.getEmployeesByNameSearch(NAME);

        assertNotNull(actual.getBody());
    }

    @Test
    void testDeleteEmployeeById_shouldDeleteAnEmployeeById() {
        when(service.deleteEmployeeById(UUID.fromString(ID))).thenReturn(NAME);

        ResponseEntity<String> actual = controller.deleteEmployeeById(ID);

        assertEquals(NAME, actual.getBody());
    }

    @Test
    void testDeleteEmployeeById_shouldReturnNotFoundWhenNameIsNull() {
        when(service.deleteEmployeeById(UUID.fromString(ID))).thenReturn(null);

        ResponseEntity<String> actual = controller.deleteEmployeeById(ID);

        assertEquals(HttpStatus.NOT_FOUND, actual.getStatusCode());
    }

    private static EmployeeResponse mockEmployee() {
        return EmployeeResponse.builder()
                .id(UUID.fromString(ID))
                .employeeName(NAME)
                .employeeSalary(SALARY)
                .employeeAge(AGE)
                .employeeTitle(TITLE)
                .employeeEmail(EMAIL)
                .build();
    }
}