package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RecoveryRequest {

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Cannot log recovery for the future")
    private LocalDate date;

    @NotNull(message = "Soreness level is required")
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 10, message = "Score cannot exceed 10")
    private Integer sorenessLevel;

    @NotNull(message = "Fatigue level is required")
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 10, message = "Score cannot exceed 10")
    private Integer fatigueLevel;

    @NotNull(message = "Stress level is required")
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 10, message = "Score cannot exceed 10")
    private Integer stressLevel;

    @NotNull(message = "Hydration level is required")
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 10, message = "Score cannot exceed 10")
    private Integer hydrationLevel;

    private String recoveryMethod;
    private String notes;
}
