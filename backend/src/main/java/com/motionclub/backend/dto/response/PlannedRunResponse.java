package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.RunType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class PlannedRunResponse {
    private Long id;
    private RunType runType;
    private LocalDate plannedDate;
    private Integer targetDistanceM;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
