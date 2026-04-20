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
public class DoseLogResponse {
    private Long id;
    private Long doseActivityId;
    private String hormoneType;
    private String activityName;
    private LocalDate logDate;
    private Integer intensity;
    private String notes;
}
