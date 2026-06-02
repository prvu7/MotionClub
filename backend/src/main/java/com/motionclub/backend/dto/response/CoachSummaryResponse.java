package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachSummaryResponse {
    private CoachStatus status;
    private LocalDate date;
    private LocalDateTime generatedAt;
    private String highlights;
    private String watchOuts;
    private String suggestion;
    private List<MissingCoachRequirement> missingRequirements;
}
