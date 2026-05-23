package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CumulativeDistanceResponse {
    private int windowDays;
    private List<CumulativePoint> current;
    private List<CumulativePoint> previous;
}
