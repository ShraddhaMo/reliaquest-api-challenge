package com.reliaquest.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeleteEmployeeRequest {

    @NotBlank(message = "name should not be blank")
    private String name;
}