package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.RunType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CompletedRunResponse {
    private Long id;
    private Long stravaActivityId;
    private String name;
    private RunType runType;
    private LocalDateTime startedAt;
    private Integer distanceMeters;
    private Integer durationSeconds;
    private Integer avgPaceSecondsPerKm;
    private Integer elevationGainMeters;
    private Integer avgHr;
    private Integer maxHr;
    private Integer calories;
    private Integer rpe;
    private String notes;
    private LocalDateTime importedAt;
    private LocalDateTime updatedAt;
}
