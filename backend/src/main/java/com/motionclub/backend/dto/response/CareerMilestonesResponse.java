package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CareerMilestonesResponse {
    private long totalDistanceMeters;
    private long totalDurationSeconds;
    private int totalRuns;
}
