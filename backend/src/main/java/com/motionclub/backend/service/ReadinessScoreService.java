package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.ReadinessScoreResponse;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.exception.IncompleteDataException;
import com.motionclub.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReadinessScoreService {

    private final ReadinessScoreRepository readinessScoreRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final RunSessionRepository runSessionRepository;
    private final SleepRepository sleepRepository;
    private final RecoveryRepository recoveryRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final MealRepository mealRepository;

    @Transactional
    public ReadinessScoreResponse calculateAndGetScore(Long userId, LocalDate date) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        Optional<ReadinessScore> existingScore = readinessScoreRepository.findByRunnerProfileIdAndDate(runnerProfile.getId(), date);
        if (existingScore.isPresent()) {
            return mapToResponse(existingScore.get());
        }

        LocalDate yesterday = date.minusDays(1);

        List<Meal> yesterdaysMeals = mealRepository.findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(runnerProfile.getId(), yesterday);
        if (yesterdaysMeals.isEmpty()) {
            throw new IncompleteDataException("You must log your meals for yesterday to calculate your Readiness Score.");
        }

        Optional<Sleep> lastNightSleep = sleepRepository.findByRunnerProfileIdAndLogDate(runnerProfile.getId(), date);
        if (lastNightSleep.isEmpty()) {
            throw new IncompleteDataException("You must log your sleep for last night to calculate your Readiness Score.");
        }

        Optional<Recovery> todayRecovery = recoveryRepository.findByRunnerProfileIdAndDate(runnerProfile.getId(), date);
        if (todayRecovery.isEmpty()) {
            throw new IncompleteDataException("You must log your recovery for today to calculate your Readiness Score.");
        }

        NutritionPlan activePlan = nutritionPlanRepository.findByRunnerProfileIdAndIsActiveTrue(runnerProfile.getId())
                .orElseThrow(() -> new IncompleteDataException("You must have an active nutrition plan to calculate your Readiness Score."));

        List<RunSession> yestardaysRuns = runSessionRepository.findAllByRunnerProfileIdOrderByDateTimeDesc(runnerProfile.getId())
                .stream()
                .filter(run -> run.getDateTime().toLocalDate().equals(yesterday))
                .toList();

        // EFFORT
        double totalTrainingLoad = 0;
        for (RunSession run : yestardaysRuns) {
            double durationMinutes = run.getDurationSeconds() / 60.0;
            totalTrainingLoad += (durationMinutes / 60.0) * run.getRpe();
        }

        double fatiguePercentage = Math.min(100.0, (totalTrainingLoad / 1000.0) * 100.0);
        int effortScore = (int)Math.round(100.0 - fatiguePercentage);

        //NUTRITION
        int calories = 0, protein = 0, carbs = 0, fat = 0;
        for ( Meal meal : yesterdaysMeals) {
            calories += meal.getCalories();
            protein += meal.getProteinG();
            carbs += meal.getCarbsG();
            fat += meal.getFatG();
        }

        double caloriesScore = calculateMacroScore(calories, activePlan.getCaloriesTarget());
        double proteinScore = calculateMacroScore(protein, activePlan.getProteinTargetG());
        double carbsScore = calculateMacroScore(carbs, activePlan.getCarbsTargetG());
        double fatScore = calculateMacroScore(fat, activePlan.getFatTargetG());

        int nutritionScore = (int)Math.round((caloriesScore + proteinScore + carbsScore + fatScore) / 4.0);

        //RECOVERY
        Sleep sleep = lastNightSleep.get();
        double sleepDurationMinutes = sleep.getDurationMinutes();
        double sleepDurationPercentage = Math.min(100.0, (sleepDurationMinutes / 480.0) * 100.0);
        double sleepScore = sleepDurationPercentage * (sleep.getSleepQuality() / 10.0);

        Recovery recovery = todayRecovery.get();
        double subjectivePoints = (10.0 - recovery.getSorenessLevel()) + (10.0 - recovery.getFatigueLevel()) + (10.0 - recovery.getStressLevel()) + recovery.getHydrationLevel();
        double subjectiveScore = (subjectivePoints / 40.0) * 100.0;
        int recoveryScore = (int)Math.round((sleepScore * 0.6) + (subjectiveScore * 0.4));

        int totalScore = (int)Math.round((effortScore * 0.40) + (nutritionScore * 0.40) + (recoveryScore * 0.20));

        ReadinessScore newReadinessScore = new ReadinessScore();
        newReadinessScore.setRunnerProfile(runnerProfile);
        newReadinessScore.setDate(date);
        newReadinessScore.setEffortScore(effortScore);
        newReadinessScore.setNutritionScore(nutritionScore);
        newReadinessScore.setRecoveryScore(recoveryScore);
        newReadinessScore.setTotalScore(totalScore);
        newReadinessScore.setNotes("Effort: " + effortScore + ", Nutrition: " + nutritionScore + ", Recovery: " + recoveryScore);

        ReadinessScore savedScore = readinessScoreRepository.save(newReadinessScore);
        return mapToResponse(savedScore);
    }

    private ReadinessScoreResponse mapToResponse(ReadinessScore score) {
        return ReadinessScoreResponse.builder()
                .date(score.getDate())
                .effortScore(score.getEffortScore())
                .recoveryScore(score.getRecoveryScore())
                .nutritionScore(score.getNutritionScore())
                .totalScore(score.getTotalScore())
                .notes(score.getNotes())
                .build();
    }

    private double calculateMacroScore(double actual, double target) {
        if (target == 0) return 0;

        double percentage = (actual / target) * 100.0;
        if (percentage <= 100.0) {
            return percentage;
        } else {
            double overage = percentage - 100.0;
            return Math.max(0.0, 100.0 - overage);
        }
    }
}
