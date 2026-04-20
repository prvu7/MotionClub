package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.NutritionPlanRequest;
import com.motionclub.backend.dto.response.NutritionPlanResponse;
import com.motionclub.backend.entity.NutritionPlan;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.repository.NutritionPlanRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NutritionPlanService {

    private final NutritionPlanRepository nutritionPlanRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional
    public NutritionPlanResponse createNutritionPlan(long userId, NutritionPlanRequest request) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        Optional<NutritionPlan> currentActivePlan = nutritionPlanRepository.findByRunnerProfileIdAndIsActiveTrue(runner.getId());

        if (currentActivePlan.isPresent()) {
            NutritionPlan oldPlan = currentActivePlan.get();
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
    public List<NutritionPlanResponse> getNutritionPlanHistory(Long userId) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        return nutritionPlanRepository.findAllByRunnerProfileIdOrderByEffectiveFromDesc(runner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NutritionPlanResponse getActivePlan(Long userId) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        NutritionPlan activePlan = nutritionPlanRepository.findByRunnerProfileIdAndIsActiveTrue(runner.getId())
                .orElseThrow(() -> new RuntimeException("No active nutrition plan found."));

        return mapToResponse(activePlan);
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
