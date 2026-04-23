package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadinessScoreResponse {
    private LocalDate date;
    private Integer effortScore;
    private Integer nutritionScore;
    private Integer recoveryScore;
    private Integer totalScore;
    private String notes;
}
