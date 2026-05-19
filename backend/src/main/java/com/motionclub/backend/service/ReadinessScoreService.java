package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.MissingComponentResponse;
import com.motionclub.backend.dto.response.ReadinessResponse;
import com.motionclub.backend.dto.response.ReadinessScoreResponse;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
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

    // --- Tunables -------------------------------------------------------------
    // Daily training load that maps to "completely cooked" (100% fatigue).
    // Old code used 1000 which made effort score effectively constant.
    // Hard session ~ 50, extreme day ~ 100.
    private static final double MAX_DAILY_TRAINING_LOAD = 100.0;

    // Target sleep window in minutes. 8h is the textbook number.
    private static final double TARGET_SLEEP_MINUTES = 480.0;

    // Component weights for the total score. Must sum to 1.0.
    private static final double EFFORT_WEIGHT = 0.40;
    private static final double NUTRITION_WEIGHT = 0.40;
    private static final double RECOVERY_WEIGHT = 0.20;

    // Sleep quality is logged on a 0-100 scale (see Sleep entity / sleep.ts).
    // The previous code divided by 10.0 which assumed a 0-10 scale and pushed
    // recovery (and therefore total) over 100.
    private static final double SLEEP_QUALITY_MAX = 100.0;

    // --- Public API -----------------------------------------------------------

    /**
     * Compute readiness for the given date, persist it (upsert), and return.
     * Returns INCOMPLETE response (with no score saved) when prerequisites
     * are missing.
     */
    @Transactional
    public ReadinessResponse calculateAndSave(Long userId, LocalDate date) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        LocalDate yesterday = date.minusDays(1);

        // Gather inputs. Don't throw on missing data — collect what's absent.
        List<Meal> yesterdaysMeals = mealRepository
                .findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(runnerProfile.getId(), yesterday);
        Optional<Sleep> lastNightSleep = sleepRepository
                .findByRunnerProfileIdAndLogDate(runnerProfile.getId(), date);
        Optional<Recovery> todayRecovery = recoveryRepository
                .findByRunnerProfileIdAndDate(runnerProfile.getId(), date);
        Optional<NutritionPlan> activePlan = nutritionPlanRepository
                .findByRunnerProfileIdAndIsActiveTrue(runnerProfile.getId());

        List<MissingComponentResponse> missing = new ArrayList<>();
        if (yesterdaysMeals.isEmpty()) {
            missing.add(MissingComponentResponse.builder()
                    .component("MEALS")
                    .message("Log your meals for yesterday to factor nutrition into your score.")
                    .build());
        }
        if (lastNightSleep.isEmpty()) {
            missing.add(MissingComponentResponse.builder()
                    .component("SLEEP")
                    .message("Log last night's sleep to factor recovery into your score.")
                    .build());
        }
        if (todayRecovery.isEmpty()) {
            missing.add(MissingComponentResponse.builder()
                    .component("RECOVERY")
                    .message("Log today's recovery (soreness, fatigue, stress, hydration) to refine your score.")
                    .build());
        }
        if (activePlan.isEmpty()) {
            missing.add(MissingComponentResponse.builder()
                    .component("NUTRITION_PLAN")
                    .message("Create an active nutrition plan so meals can be scored against targets.")
                    .build());
        }

        if (!missing.isEmpty()) {
            return ReadinessResponse.builder()
                    .status("INCOMPLETE")
                    .score(null)
                    .missing(missing)
                    .build();
        }

        int effortScore = computeEffortScore(runnerProfile.getId(), yesterday);
        int nutritionScore = computeNutritionScore(yesterdaysMeals, activePlan.get());
        int recoveryScore = computeRecoveryScore(lastNightSleep.get(), todayRecovery.get());

        int totalScore = (int) Math.round(
                effortScore * EFFORT_WEIGHT
                        + nutritionScore * NUTRITION_WEIGHT
                        + recoveryScore * RECOVERY_WEIGHT);

        readinessScoreRepository.findByRunnerProfileIdAndDate(runnerProfile.getId(), date)
                .ifPresent(readinessScoreRepository::delete);

        ReadinessScore score = new ReadinessScore();
        score.setRunnerProfile(runnerProfile);
        score.setDate(date);
        score.setEffortScore(effortScore);
        score.setNutritionScore(nutritionScore);
        score.setRecoveryScore(recoveryScore);
        score.setTotalScore(totalScore);
        score.setNotes("Effort: " + effortScore
                + ", Nutrition: " + nutritionScore
                + ", Recovery: " + recoveryScore);

        ReadinessScore saved = readinessScoreRepository.save(score);

        return ReadinessResponse.builder()
                .status("COMPLETE")
                .score(mapToResponse(saved))
                .missing(List.of())
                .build();
    }

    @Transactional(readOnly = true)
    public ReadinessResponse getSavedScore(Long userId, LocalDate date) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        return readinessScoreRepository.findByRunnerProfileIdAndDate(runnerProfile.getId(), date)
                .map(s -> ReadinessResponse.builder()
                        .status("COMPLETE")
                        .score(mapToResponse(s))
                        .missing(List.of())
                        .build())
                .orElseGet(() -> ReadinessResponse.builder()
                        .status("INCOMPLETE")
                        .score(null)
                        .missing(List.of(MissingComponentResponse.builder()
                                .component("NOT_YET_CALCULATED")
                                .message("Readiness hasn't been calculated for this date. Tap 'Refresh' to compute it.")
                                .build()))
                        .build());
    }


    private int computeEffortScore(Long profileId, LocalDate yesterday) {
        List<RunSession> yesterdaysRuns = runSessionRepository
                .findAllByRunnerProfileIdOrderByDateTimeDesc(profileId)
                .stream()
                .filter(run -> run.getDateTime() != null
                        && run.getDateTime().toLocalDate().equals(yesterday))
                .filter(run -> run.getStatus() == SessionStatus.COMPLETED
                        || run.getStatus() == SessionStatus.PARTIAL)
                .toList();

        double totalTrainingLoad = 0.0;
        for (RunSession run : yesterdaysRuns) {
            if (run.getDurationSeconds() == null || run.getRpe() == null) continue;
            if (run.getDurationSeconds() <= 0 || run.getRpe() <= 0) continue;

            double durationHours = run.getDurationSeconds() / 3600.0;
            totalTrainingLoad += durationHours * run.getRpe();
        }

        double fatiguePercentage = Math.min(100.0,
                (totalTrainingLoad / MAX_DAILY_TRAINING_LOAD) * 100.0);
        return (int) Math.round(100.0 - fatiguePercentage);
    }

    private int computeNutritionScore(List<Meal> meals, NutritionPlan plan) {
        int calories = 0, protein = 0, carbs = 0, fat = 0;
        for (Meal meal : meals) {
            calories += nullSafe(meal.getCalories());
            protein += nullSafeDouble(meal.getProteinG());
            carbs += nullSafeDouble(meal.getCarbsG());
            fat += nullSafeDouble(meal.getFatG());
        }

        double caloriesScore = macroScore(calories, plan.getCaloriesTarget());
        double proteinScore = macroScore(protein, plan.getProteinTargetG());
        double carbsScore = macroScore(carbs, plan.getCarbsTargetG());
        double fatScore = macroScore(fat, plan.getFatTargetG());

        return (int) Math.round((caloriesScore + proteinScore + carbsScore + fatScore) / 4.0);
    }

    private int computeRecoveryScore(Sleep sleep, Recovery recovery) {
        double sleepDurationPercentage = Math.min(100.0, (sleep.getDurationMinutes() / TARGET_SLEEP_MINUTES) * 100.0);
        double sleepScore = sleepDurationPercentage * (sleep.getSleepQuality() / SLEEP_QUALITY_MAX);
        double subjectivePoints = (10.0 - recovery.getSorenessLevel()) + (10.0 - recovery.getFatigueLevel()) + (10.0 - recovery.getStressLevel()) + recovery.getHydrationLevel();
        double subjectiveScore = (subjectivePoints / 40.0) * 100.0;

        return (int) Math.round((sleepScore * 0.6) + (subjectiveScore * 0.4));
    }

    private double macroScore(double actual, double target) {
        if (target == 0) return 0;
        double percentage = (actual / target) * 100.0;
        if (percentage <= 100.0) return percentage;
        double overage = percentage - 100.0;
        return Math.max(0.0, 100.0 - overage);
    }

    private int nullSafe(Integer v) {
        return v == null ? 0 : v;
    }
    private double nullSafeDouble(Double v) {
        return v == null ? 0.0 : v;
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
}