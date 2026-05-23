package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.RunType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PaceTrendPoint {
    private Long runId;
    private LocalDateTime startedAt;
    private Integer distanceMeters;
    private Integer avgPaceSecondsPerKm;
    private RunType runType;
}
