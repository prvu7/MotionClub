package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FavoriteMealRequest {

    @NotBlank(message = "Food name is required")
    @Size(max = 255, message = "Food name is too long")
    private String foodName;

    @NotNull(message = "Calories is required")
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
