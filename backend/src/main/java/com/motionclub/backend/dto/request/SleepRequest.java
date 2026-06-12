package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class SleepRequest {

    @NotNull(message = "Log date is required")
    @PastOrPresent(message = "Cannot log sleep for the future")
    private LocalDate logDate;

    @NotNull(message = "Sleep start time is required")
    private LocalDateTime sleepStart;

    @NotNull(message = "Sleep end time is required")
    private LocalDateTime sleepEnd;

    @NotNull(message ="Sleep quality is required")
    @Min(value = 1, message = "Sleep quality must be at least 1")
    @Max(value = 100, message = "Sleep quality must be at most 100")
    private Integer sleepQuality;

    private String notes;
}
