package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VolumeComparisonResponse {
    private int windowDays;
    private PeriodVolume current;
    private PeriodVolume previous;
}
