package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class TrainingAdherenceResponse {
    private Double adherencePercent;
    private int totalPlans;
    private int completedPlans;
    private int missedPlans;
    private int bonusRuns;
    private int windowDays;
    private LocalDate windowStart;
    private LocalDate windowEnd;
}
