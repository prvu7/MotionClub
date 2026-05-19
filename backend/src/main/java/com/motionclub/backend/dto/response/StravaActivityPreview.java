package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class StravaActivityPreview {
    private Long stravaActivityId;
    private String name;
    private String sportType;
    private LocalDateTime startedAt;
    private Integer distanceMeters;
    private Integer durationSeconds;
    private boolean alreadyImported;
}
