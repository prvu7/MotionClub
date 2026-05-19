package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.RunType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PlannedRunRequest {

    @NotNull(message = "Run type is required")
    private RunType runType;

    @NotNull(message = "Planned date is required")
    @FutureOrPresent(message = "Planned date cannot be in the past")
    private LocalDate plannedDate;

    @Min(value = 0, message = "Target distance cannot be negative")
    @Max(value = 100000, message = "Target distance must be at most 100000 meters")
    private Integer targetDistanceM;

    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;
}
