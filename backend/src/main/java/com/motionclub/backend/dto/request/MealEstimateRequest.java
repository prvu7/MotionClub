package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MealEstimateRequest {

    @NotBlank(message = "Query is required")
    @Size(max = 1000, message = "Query cannot exceed 1000 characters")
    private String query;
}
