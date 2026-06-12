package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.NutritionPlanRequest;
import com.motionclub.backend.dto.response.NutritionPlanResponse;
import com.motionclub.backend.dto.response.SuggestedPlanResponse;
import com.motionclub.backend.entity.NutritionPlan;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.IncompleteDataException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.NutritionPlanRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NutritionPlanService {

    private final NutritionPlanRepository nutritionPlanRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional
    public NutritionPlanResponse createNutritionPlan(long userId, NutritionPlanRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);

        LocalDate today = LocalDate.now();
        if (request.getEffectiveFrom().isBefore(today)) {
            throw new IncompleteDataException("Effective-from date cannot be in the past.");
        }

        Optional<NutritionPlan> currentActivePlan = nutritionPlanRepository.findByRunnerProfileIdAndIsActiveTrue(runner.getId());

        if (currentActivePlan.isPresent()) {
            NutritionPlan oldPlan = currentActivePlan.get();

            if (!request.getEffectiveFrom().isAfter(oldPlan.getEffectiveFrom())) {
                throw new IncompleteDataException("New plan must start after the current plan's effective-from date.");
            }

            oldPlan.setIsActive(false);
            oldPlan.setEffectiveTo(request.getEffectiveFrom().minusDays(1));
            nutritionPlanRepository.save(oldPlan);
        }

        NutritionPlan newPlan = new NutritionPlan();
        newPlan.setRunnerProfile(runner);
        newPlan.setCaloriesTarget(request.getCaloriesTarget());
        newPlan.setProteinTargetG(request.getProteinTargetG());
        newPlan.setCarbsTargetG(request.getCarbsTargetG());
        newPlan.setFatTargetG(request.getFatTargetG());
        newPlan.setEffectiveFrom(request.getEffectiveFrom());
        newPlan.setEffectiveTo(null);
        newPlan.setIsActive(true);

        NutritionPlan savedPlan = nutritionPlanRepository.save(newPlan);
        return mapToResponse(savedPlan);
    }

    @Transactional(readOnly = true)
    public NutritionPlanResponse getActivePlan(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);

        NutritionPlan activePlan = nutritionPlanRepository.findByRunnerProfileIdAndIsActiveTrue(runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No active nutrition plan found."));

        return mapToResponse(activePlan);
    }

    @Transactional(readOnly = true)
    public SuggestedPlanResponse suggestPlan(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);

        List<String> missing = new ArrayList<>();
        if (runner.getDateOfBirth() == null) missing.add("date of birth");
        if (runner.getHeightCm() == null) missing.add("height");
        if (runner.getWeightKg() == null) missing.add("weight");
        if (runner.getGender() == null) missing.add("gender");
        if (runner.getExperienceLevel() == null) missing.add("experience level");
        if (!missing.isEmpty()) {
            throw new IncompleteDataException("Complete your profile to generate a plan. Missing: " + String.join(", ", missing) + ".");
        }

        int age = Period.between(runner.getDateOfBirth(), LocalDate.now()).getYears();
        if (age < 14 || age > 100) {
            throw new IncompleteDataException("Age out of supported range for plan suggestion.");
        }

        double weight = runner.getWeightKg();
        double height = runner.getHeightCm();

        double bmr = switch (runner.getGender()) {
            case MALE -> 10 * weight + 6.25 * height - 5 * age + 5;
            case FEMALE -> 10 * weight + 6.25 * height - 5 * age - 161;
            case PREFER_NOT_TO_SAY -> 10 * weight + 6.25 * height - 5 * age - 78;
        };

        double activityMultiplier = switch (runner.getExperienceLevel()) {
            case BEGINNER -> 1.40;
            case INTERMEDIATE -> 1.55;
            case ADVANCED -> 1.75;
            case ELITE -> 1.90;
        };

        double tdee = bmr * activityMultiplier;

        double proteinG = 1.6 * weight;
        double fatG = (tdee * 0.25) / 9.0;
        double carbsG = (tdee - (proteinG * 4 + fatG * 9)) / 4.0;

        return SuggestedPlanResponse.builder()
                .caloriesTarget(roundToNearest((int) Math.round(tdee), 10))
                .proteinTargetG(roundToNearestHalf(proteinG, 5))
                .carbsTargetG(roundToNearestHalf(carbsG, 5))
                .fatTargetG(roundToNearestHalf(fatG, 5))
                .build();
    }

    private int roundToNearest(int value, int step) {
        return ((value + step / 2) / step) * step;
    }

    private double roundToNearestHalf(double value, double step) {
        return Math.round(value / step) * step;
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    private NutritionPlanResponse mapToResponse(NutritionPlan plan) {
        return NutritionPlanResponse.builder()
                .id(plan.getId())
                .caloriesTarget(plan.getCaloriesTarget())
                .proteinTargetG(plan.getProteinTargetG())
                .carbsTargetG(plan.getCarbsTargetG())
                .fatTargetG(plan.getFatTargetG())
                .effectiveFrom(plan.getEffectiveFrom())
                .effectiveTo(plan.getEffectiveTo())
                .isActive(plan.getIsActive())
                .build();
    }
}
