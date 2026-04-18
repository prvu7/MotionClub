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
public class RecoveryResponse {

    private Long id;
    private LocalDate date;
    private Integer sorenessLevel;
    private Integer fatigueLevel;
    private Integer stressLevel;
    private Integer hydrationLevel;
    private String recoveryMethod;
    private String notes;
}
