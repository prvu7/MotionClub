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
public class DoseLogRequest {

    @NotNull(message = "ID is required")
    private Long doseActivityId;

    @NotNull(message = "Log date is required")
    @PastOrPresent(message = "Cannot log future activities")
    private LocalDate logDate;

    @NotNull(message = "Intensity is required")
    @Min(value = 1, message = "Intensity must be at least 1")
    @Max(value = 10, message = "Intensity cannot exceed 10")
    private Integer intensity;

    private String notes;
}
