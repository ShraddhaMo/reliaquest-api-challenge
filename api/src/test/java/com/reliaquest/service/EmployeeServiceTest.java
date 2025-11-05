package com.reliaquest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.dto.response.EmployeeResponse;
import com.reliaquest.api.dto.response.MockResponse;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    private static final String NAME1 = "John Doe";
    private static final String NAME2 = "Jane Smith";

    private static final Integer SALARY1 = 6000;
    private static final Integer SALARY2 = 7000;

    private static final String ID = "51834f98-3382-452f-961b-7c2989a96125";

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService service;

    @Test
    void testGetAllEmployees_shouldReturnsAllEmployees() {
        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse[]>>>any()))
                .thenReturn(ResponseEntity.ok(getMockedEmployeesResponse()));

        ResponseEntity<List<EmployeeResponse>> actual = service.getAllEmployees();

        assertNotNull(actual.getBody());
        assertEquals(2, actual.getBody().size());
    }

    @Test
    void testGetEmployeesByNameSearch_shouldReturnMatchedString() {
        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse[]>>>any()))
                .thenReturn(ResponseEntity.ok(getMockedEmployeesResponse()));
        ResponseEntity<List<EmployeeResponse>> response = service.getEmployeesByNameSearch("Jane");

        assertNotNull(response.getBody());
        assertEquals(NAME2, response.getBody().get(0).getEmployeeName());
    }

    @Test
    void testGetEmployeeById_shouldReturnAnEmployee() {
        EmployeeResponse employee1 = EmployeeResponse.builder()
                .id(UUID.fromString(ID))
                .employeeName(NAME2)
                .build();
        MockResponse<EmployeeResponse> mockResponse = new MockResponse<>();
        mockResponse.setData(employee1);

        when(restTemplate.exchange(
                        contains("/" + employee1.getId()),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse>>>any()))
                .thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<EmployeeResponse> response =
                service.getEmployeeById(employee1.getId().toString());
        assertNotNull(response.getBody());
        assertEquals(employee1.getEmployeeName(), response.getBody().getEmployeeName());
    }

    @Test
    void testGetHighestSalaryOfEmployees_shouldReturnMaxSalary() {
        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse[]>>>any()))
                .thenReturn(ResponseEntity.ok(getMockedEmployeesResponse()));

        ResponseEntity<Integer> result = service.getHighestSalaryOfEmployees();
        assertEquals(SALARY2, result.getBody());
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_shouldReturnSortedNames() {
        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse[]>>>any()))
                .thenReturn(ResponseEntity.ok(getMockedEmployeesResponse()));

        ResponseEntity<List<String>> response = service.getTopTenHighestEarningEmployeeNames();

        assertEquals(Arrays.asList(NAME2, NAME1), response.getBody());
    }

    @Test
    void testCreateEmployee_shouldReturnACreatedEmployee() {
        CreateEmployeeRequest request =
                CreateEmployeeRequest.builder().name(NAME1).salary(SALARY1).build();

        EmployeeResponse createdEmployee = EmployeeResponse.builder()
                .employeeName(NAME1)
                .employeeSalary(SALARY1)
                .build();

        MockResponse<EmployeeResponse> mockResponse = new MockResponse<>();
        mockResponse.setData(createdEmployee);

        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse>>>any()))
                .thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<EmployeeResponse> actual = service.createEmployee(request);

        EmployeeResponse expected = EmployeeResponse.builder()
                .employeeName(NAME1)
                .employeeSalary(SALARY1)
                .build();
        assertEquals(expected, actual.getBody());
    }

    @Test
    void testDeleteEmployeeById_shouldReturnADeletedEmployeeName() {
        EmployeeResponse employee =
                EmployeeResponse.builder().employeeName(NAME2).build();

        MockResponse<EmployeeResponse> getResponse = new MockResponse<>();
        getResponse.setData(employee);

        MockResponse<Boolean> deleteResponse = new MockResponse<>();
        deleteResponse.setData(true);

        when(restTemplate.exchange(
                        contains(ID),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse>>>any()))
                .thenReturn(ResponseEntity.ok(getResponse));

        when(restTemplate.exchange(
                        anyString(),
                        any(),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<Boolean>>>any()))
                .thenReturn(ResponseEntity.ok(deleteResponse));

        String result = service.deleteEmployeeById(UUID.fromString(ID));

        assertEquals(NAME2, result);
    }

    @Test
    void testDeleteEmployeeById_shouldReturnNullIfNotFound() {
        MockResponse<EmployeeResponse> getResponse = new MockResponse<>();
        getResponse.setData(null);

        when(restTemplate.exchange(
                        contains(ID),
                        any(),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<MockResponse<EmployeeResponse>>>any()))
                .thenReturn(ResponseEntity.ok(getResponse));

        String result = service.deleteEmployeeById(UUID.fromString(ID));
        assertNull(result);
    }

    private MockResponse<EmployeeResponse[]> getMockedEmployeesResponse() {
        EmployeeResponse employeeResponse1 = EmployeeResponse.builder()
                .employeeName(NAME1)
                .employeeSalary(SALARY1)
                .build();
        EmployeeResponse employeeResponse2 = EmployeeResponse.builder()
                .employeeName(NAME2)
                .employeeSalary(SALARY2)
                .build();

        MockResponse<EmployeeResponse[]> mockResponse = new MockResponse<>();
        mockResponse.setData(new EmployeeResponse[] {employeeResponse1, employeeResponse2});

        return mockResponse;
    }
}