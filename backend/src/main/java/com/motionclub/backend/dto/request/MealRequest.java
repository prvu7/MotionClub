package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.MealType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MealRequest {

    @NotNull(message = "Log date is required")
    @PastOrPresent(message = "Cannot log meals in the future")
    private LocalDate logDate;

    @NotNull(message = "Meal type is required")
    private MealType mealType;

    @NotBlank(message = "Food name is required")
    private String foodName;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private String unit;

    @NotNull(message = "Calories are required")
    @Min(value = 0, message = "Calories cannot be negative")
    private Integer calories;

    @NotNull(message = "Protein is required")
    @DecimalMin(value = "0.0", message = "Protein cannot be negative")
    private Double proteinG;

    @NotNull(message = "Carbs are required")
    @DecimalMin(value = "0.0", message = "Carbs cannot be negative")
    private Double carbsG;

    @NotNull(message = "Fat is required")
    @DecimalMin(value = "0.0", message = "Fat cannot be negative")
    private Double fatG;
}
