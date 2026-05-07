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
public class NutritionSummaryResponse {

    private LocalDate date;

    private Integer caloriesTarget;
    private Double proteinTargetG;
    private Double carbsTargetG;
    private Double fatTargetG;

    private Integer caloriesConsumed;
    private Double proteinConsumedG;
    private Double carbsConsumedG;
    private Double fatConsumedG;

    private Integer caloriesRemaining;
    private Double proteinRemainingG;
    private Double carbsRemainingG;
    private Double fatRemainingG;

    private Double caloriesProgressPct;
    private Double proteinProgressPct;
    private Double carbsProgressPct;
    private Double fatProgressPct;

    private List<MealResponse> meals;
}
