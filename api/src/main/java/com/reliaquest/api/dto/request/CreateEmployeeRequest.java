package com.reliaquest.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateEmployeeRequest {

    @NotBlank(message = "name should not be blank")
    private String name;

    @NotNull(message = "salary should not be null") @Positive(message = "salary should not be less than zero") private Integer salary;

    @NotNull(message = "age should not be null") @Min(value = 16, message = "age should be more than 16")
    @Max(value = 75, message = "age should be less than 75")
    private Integer age;

    @NotBlank(message = "title should not be blank")
    private String title;
}