package com.reliaquest.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MockResponse<T> {

    @JsonProperty("data")
    private T data;

    @JsonProperty("status")
    private String status;
}