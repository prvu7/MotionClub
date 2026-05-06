package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.MealRequest;
import com.motionclub.backend.dto.response.MealResponse;
import com.motionclub.backend.entity.ActivityType;
import com.motionclub.backend.entity.Meal;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.MealRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MealService {

    private final MealRepository mealRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public MealResponse logMeal(Long userId, MealRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);

        Meal meal = new Meal();
        meal.setRunnerProfile(runner);
        applyRequest(meal, request);

        Meal savedMeal = mealRepository.save(meal);
        streakService.logActivity(runner.getId(), request.getLogDate(), ActivityType.NUTRITION);
        return mapToResponse(savedMeal);
    }

    @Transactional
    public MealResponse updateMeal(Long userId, Long mealId, MealRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);

        Meal meal = mealRepository.findByIdAndRunnerProfileId(mealId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Meal not found with id: " + mealId));

        applyRequest(meal, request);
        Meal savedMeal = mealRepository.save(meal);
        return mapToResponse(savedMeal);
    }

    @Transactional
    public void deleteMeal(Long userId, Long mealId) {
        RunnerProfile runner = getRunnerProfile(userId);

        Meal meal = mealRepository.findByIdAndRunnerProfileId(mealId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Meal not found with id: " + mealId));

        mealRepository.delete(meal);
    }

    @Transactional(readOnly = true)
    public List<MealResponse> getMealsByDate(Long userId, LocalDate date) {
        RunnerProfile profile = getRunnerProfile(userId);

        return mealRepository.findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(profile.getId(), date)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    private void applyRequest(Meal meal, MealRequest request) {
        meal.setLogDate(request.getLogDate());
        meal.setMealType(request.getMealType());
        meal.setFoodName(request.getFoodName());
        meal.setQuantity(request.getQuantity());
        meal.setUnit(request.getUnit());
        meal.setCalories(request.getCalories());
        meal.setProteinG(request.getProteinG());
        meal.setCarbsG(request.getCarbsG());
        meal.setFatG(request.getFatG());
    }

    private MealResponse mapToResponse(Meal meal) {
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
