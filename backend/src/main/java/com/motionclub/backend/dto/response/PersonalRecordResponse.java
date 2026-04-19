package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalRecordResponse {
    private Long id;
    private String raceDistance;
    private Integer durationSeconds;
    private Integer paceSecondsPerKm;
    private LocalDate achievedOn;
    private String raceName;
    private String location;
    private String notes;
}
