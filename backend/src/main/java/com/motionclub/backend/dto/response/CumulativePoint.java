package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CumulativePoint {
    private int dayIndex;
    private long cumulativeDistanceMeters;
}
