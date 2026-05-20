package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadinessScoreResponse {
    private ReadinessStatus status;
    private LocalDate date;
    private Integer totalScore;
    private Integer sleepScore;
    private Integer recoveryScore;
    private Integer trainingLoadScore;

    private List<MissingRequirement> missingRequirements;
}
