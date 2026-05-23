package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class HeatmapCell {
    private LocalDate date;
    private long totalDistanceMeters;
    private int runCount;
}
