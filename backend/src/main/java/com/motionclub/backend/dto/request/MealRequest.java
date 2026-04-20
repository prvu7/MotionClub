package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MealRequest {

    @NotNull(message = "Log date is required")
    @PastOrPresent(message = "Cannot log meals in the future")
    private LocalDate logDate;

    @NotBlank(message = "Meal type is required (e.g., 'Breakfast', 'Post-Run')")
    private String mealType;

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
    @Min(value = 0, message = "Protein cannot be negative")
    private Integer proteinG;

    @NotNull(message = "Carbs are required")
    @Min(value = 0, message = "Carbs cannot be negative")
    private Integer carbsG;

    @NotNull(message = "Fat is required")
    @Min(value = 0, message = "Fat cannot be negative")
    private Integer fatG;
}
