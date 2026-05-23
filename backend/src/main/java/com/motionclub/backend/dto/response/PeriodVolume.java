package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class PeriodVolume {
    private LocalDate startDate;
    private LocalDate endDate;
    private long totalDistanceMeters;
    private long totalDurationSeconds;
    private int runCount;
    private int totalElevationGainMeters;
}
