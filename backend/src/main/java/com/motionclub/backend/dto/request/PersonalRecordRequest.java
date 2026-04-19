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
public class PersonalRecordRequest {

    @NotBlank(message = "Race distance is required (e.g., '5K', 'Marathon')")
    private String raceDistance;

    @NotNull(message = "Duration in seconds is required")
    @Min(value = 1, message = "Duration must be greater than zero")
    private Integer durationSeconds;

    @Min(value = 1, message = "Pace must be greater than zero")
    private Integer paceSecondsPerKm;

    @NotNull(message = "Date achieved is required")
    @PastOrPresent(message = "You cannot log a PR in the future!")
    private LocalDate achievedOn;

    private String raceName;
    private String location;
    private String notes;
}
