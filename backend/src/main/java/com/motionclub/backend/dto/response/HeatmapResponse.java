package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class HeatmapResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<HeatmapCell> cells;
}
