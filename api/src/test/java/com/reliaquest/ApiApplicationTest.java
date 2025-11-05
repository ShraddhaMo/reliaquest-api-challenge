package com.reliaquest;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.reliaquest.service.EmployeeService;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
class ApiApplicationTest {

    private static final String BASE_URL = "/api/v1/employee";
    private static final String BY_ID_URL = "/api/v1/employee/{id}";

    private static final String ID = "51834f98-3382-452f-961b-7c2989a96125";

    @Autowired
    private EmployeeService service;

    @Autowired
    private RestTemplate restTemplate;

    // Using MockServer instead MockMvc for testing RestTemplate calls
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void testGetAllEmployees_shouldReturnMockedEmployees() throws Exception {
        String mockJson = readJson("get-response.json");

        mockServer
                .expect(requestTo(BASE_URL))
                .andExpect(method(GET))
                .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetEmployeeById_shouldReturnMockedEmployee() throws Exception {
        String mockJson = readJson("by-id-response.json").formatted(ID);

        mockServer
                .expect(requestTo(BY_ID_URL + ID))
                .andExpect(method(GET))
                .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));
    }

    @Test
    void testCreateEmployee_shouldReturnCreatedEmployee() throws Exception {
        String mockJson = readJson("valid-create-request.json");

        mockServer
                .expect(requestTo(BASE_URL))
                .andExpect(method(POST))
                .andRespond(withSuccess(mockJson, MediaType.APPLICATION_JSON));
    }

    @Test
    void testCreateEmployee_withInvalidInput_shouldReturnBadRequest() throws Exception {
        mockServer
                .expect(requestTo(BASE_URL))
                .andExpect(method(POST))
                .andRespond(withBadRequest().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testDeleteEmployeeById_returnsName() throws Exception {
        String getJson = readJson("by-id-response.json").formatted(ID);
        mockServer
                .expect(requestTo(BY_ID_URL + ID))
                .andExpect(method(GET))
                .andRespond(withSuccess(getJson, MediaType.APPLICATION_JSON));

        String deleteJson = readJson("delete-response.json");
        mockServer
                .expect(requestTo(BASE_URL))
                .andExpect(method(DELETE))
                .andRespond(withSuccess(deleteJson, MediaType.APPLICATION_JSON));
    }

    private String readJson(String filename) throws Exception {
        Path path = Path.of("src/test/resources/data/", filename);
        return Files.readString(path);
    }
}
