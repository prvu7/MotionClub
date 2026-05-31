package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuggestedPlanResponse {
    private Integer caloriesTarget;
    private Double proteinTargetG;
    private Double carbsTargetG;
    private Double fatTargetG;
}
