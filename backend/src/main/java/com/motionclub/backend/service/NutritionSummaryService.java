package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.MealResponse;
import com.motionclub.backend.dto.response.NutritionSummaryResponse;
import com.motionclub.backend.entity.Meal;
import com.motionclub.backend.entity.NutritionPlan;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.MealRepository;
import com.motionclub.backend.repository.NutritionPlanRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NutritionSummaryService {

    private final RunnerProfileRepository runnerProfileRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final MealRepository mealRepository;

    @Transactional(readOnly = true)
    public NutritionSummaryResponse getDailySummary(Long userId, LocalDate date) {
        RunnerProfile runner = runnerProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));

        Optional<NutritionPlan> planOptional = nutritionPlanRepository.findPlanEffectiveOnDate(runner.getId(), date);

        List<Meal> meals = mealRepository.findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(runner.getId(), date);

        int caloriesConsumed = 0;
        double proteinConsumed = 0.0;
        double carbsConsumed = 0.0;
        double fatConsumed = 0.0;

        for (Meal meal : meals) {
            caloriesConsumed += meal.getCalories();
            proteinConsumed += meal.getProteinG();
            carbsConsumed += meal.getCarbsG();
            fatConsumed += meal.getFatG();
        }

        NutritionSummaryResponse.NutritionSummaryResponseBuilder builder =
                NutritionSummaryResponse.builder()
                        .date(date)
                        .caloriesConsumed(caloriesConsumed)
                        .proteinConsumedG(roundOneDecimal(proteinConsumed))
                        .carbsConsumedG(roundOneDecimal(carbsConsumed))
                        .fatConsumedG(roundOneDecimal(fatConsumed))
                        .meals(meals.stream().map(this::mapMealToResponse).toList());

        if (planOptional.isPresent()) {
            NutritionPlan plan = planOptional.get();

            builder.caloriesTarget(plan.getCaloriesTarget())
                    .proteinTargetG(plan.getProteinTargetG())
                    .carbsTargetG(plan.getCarbsTargetG())
                    .fatTargetG(plan.getFatTargetG())
                    .caloriesRemaining(plan.getCaloriesTarget() - caloriesConsumed)
                    .proteinRemainingG(roundOneDecimal(plan.getProteinTargetG() - proteinConsumed))
                    .carbsRemainingG(roundOneDecimal(plan.getCarbsTargetG() - carbsConsumed))
                    .fatRemainingG(roundOneDecimal(plan.getFatTargetG() - fatConsumed))
                    .caloriesProgressPct(progressPct(caloriesConsumed, plan.getCaloriesTarget()))
                    .proteinProgressPct(progressPct(proteinConsumed, plan.getProteinTargetG()))
                    .carbsProgressPct(progressPct(carbsConsumed, plan.getCarbsTargetG()))
                    .fatProgressPct(progressPct(fatConsumed, plan.getFatTargetG()));
        }
        return builder.build();
    }

    private Double progressPct(double consumed, Number target) {
        if (target == null || target.doubleValue() == 0.0) {
            return null;
        }
        return roundOneDecimal((consumed / target.doubleValue()) * 100.0);
    }

    private Double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private MealResponse mapMealToResponse(Meal meal) {
        return MealResponse.builder()
                .id(meal.getId())
                .logDate(meal.getLogDate())
                .mealType(meal.getMealType())
                .foodName(meal.getFoodName())
                .quantity(meal.getQuantity())
                .unit(meal.getUnit())
                .calories(meal.getCalories())
                .proteinG(meal.getProteinG())
                .carbsG(meal.getCarbsG())
                .fatG(meal.getFatG())
                .loggedAt(meal.getLoggedAt())
                .build();
    }
}
