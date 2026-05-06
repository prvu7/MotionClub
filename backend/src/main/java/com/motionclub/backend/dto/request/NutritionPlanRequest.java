package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NutritionPlanRequest {

    @NotNull(message = "Calorie target is required")
    @Min(value = 1000, message = "Calories must be at least 1000")
    private Integer caloriesTarget;

    @NotNull(message = "Protein target is required")
    @DecimalMin(value = "0.0", message = "Macros cannot be negative")
    private Double proteinTargetG;

    @NotNull(message = "Carb target is required")
    @DecimalMin(value = "0.0", message = "Macros cannot be negative")
    private Double carbsTargetG;

    @NotNull(message = "Fat target is required")
    @DecimalMin(value = "0.0", message = "Macros cannot be negative")
    private Double fatTargetG;

    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;
}
