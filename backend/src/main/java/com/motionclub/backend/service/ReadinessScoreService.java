package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.*;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReadinessScoreService {

    private final ReadinessScoreRepository readinessScoreRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final SleepRepository sleepRepository;
    private final RecoveryRepository recoveryRepository;
    private final CompletedRunRepository completedRunRepository;

    private static final double SLEEP_WEIGHT = 0.40;
    private static final double RECOVERY_WEIGHT = 0.20;
    private static final double TRAINING_LOAD_WEIGHT = 0.40;
    private static final int SLEEP_5H = 300;
    private static final int SLEEP_6H = 360;
    private static final int SLEEP_7H = 420;
    private static final int SLEEP_8H = 480;
    private static final int DEFAULT_RPE = 5;

    @Transactional
    public ReadinessScoreResponse getTodayReadinessScore(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        LocalDate today = LocalDate.now();

        Optional<ReadinessScore> existing = readinessScoreRepository
                .findByRunnerProfileIdAndDate(profile.getId(), today);
        if (existing.isPresent()) {
            return mapToAvailableResponse(existing.get());
        }

        List<MissingRequirement> missing = checkPrerequisites(profile.getId(), today);
        if (!missing.isEmpty()) {
            return ReadinessScoreResponse.builder()
                    .status(ReadinessStatus.UNAVAILABLE)
                    .date(today)
                    .missingRequirements(missing)
                    .build();
        }

        ReadinessScore computed = computeAndSave(profile, today);
        return mapToAvailableResponse(computed);
    }

    @Transactional(readOnly = true)
    public List<ReadinessScoreResponse> getHistory(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        return readinessScoreRepository.findAllByRunnerProfileIdOrderByDateDesc(profile.getId())
                .stream()
                .map(this::mapToAvailableResponse)
                .toList();
    }

    private List<MissingRequirement> checkPrerequisites(Long profileId, LocalDate today) {
        List<MissingRequirement> missing = new ArrayList<>();

        if (sleepRepository.findByRunnerProfileIdAndLogDate(profileId, today).isEmpty()) {
            missing.add(MissingRequirement.SLEEP_NOT_LOGGED_TODAY);
        }

        if (recoveryRepository.findByRunnerProfileIdAndDate(profileId, today).isEmpty()) {
            missing.add(MissingRequirement.RECOVERY_NOT_LOGGED_TODAY);
        }

        LocalDateTime sevenDaysAgo = today.minusDays(6).atStartOfDay();
        LocalDateTime endOfToday = today.atTime(23, 59, 59);
        List<CompletedRun> recentRuns = completedRunRepository
                .findByRunnerProfileIdAndStartedAtBetween(profileId, sevenDaysAgo, endOfToday);
        if (recentRuns.isEmpty()) {
            missing.add(MissingRequirement.NO_RUNS_IN_LAST_7_DAYS);
        }

        return missing;
    }

    private ReadinessScore computeAndSave(RunnerProfile profile, LocalDate today) {
        Sleep sleep = sleepRepository.findByRunnerProfileIdAndLogDate(profile.getId(), today)
                .orElseThrow(() -> new ResourceNotFoundException("Sleep not found."));
        Recovery recovery = recoveryRepository.findByRunnerProfileIdAndDate(profile.getId(), today)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery not found."));

        LocalDateTime sevenDaysAgo = today.minusDays(6).atStartOfDay();
        LocalDateTime endOfToday = today.atTime(23, 59, 59);
        List<CompletedRun> recentRuns = completedRunRepository
                .findByRunnerProfileIdAndStartedAtBetween(profile.getId(), sevenDaysAgo, endOfToday);

        int sleepScore = computeSleepScore(sleep);
        int recoveryScore = computeRecoveryScore(recovery);
        int trainingLoadScore = computeTrainingLoadScore(recentRuns);

        int totalScore = (int) Math.round(
                SLEEP_WEIGHT * sleepScore
                        + RECOVERY_WEIGHT * recoveryScore
                        + TRAINING_LOAD_WEIGHT * trainingLoadScore
        );

        ReadinessScore score = ReadinessScore.builder()
                .runnerProfile(profile)
                .date(today)
                .sleepScore(sleepScore)
                .recoveryScore(recoveryScore)
                .trainingLoadScore(trainingLoadScore)
                .totalScore(totalScore)
                .build();

        return readinessScoreRepository.save(score);
    }

    int computeSleepScore(Sleep sleep) {
        int durationScore = computeSleepDurationScore(sleep.getDurationMinutes());
        int qualityScore = sleep.getSleepQuality();

        return (int) Math.round(0.60 * durationScore + 0.40 * qualityScore);
    }

    private int computeSleepDurationScore(Integer durationMinutes) {
        if (durationMinutes == null || durationMinutes <= 0) {
            return 0;
        }
        int d = durationMinutes;

        if (d >= SLEEP_8H) {
            return 100;
        } else if (d >= SLEEP_7H) {
            return (int) Math.round(85 + (d - SLEEP_7H) * (100.0 - 85.0) / (SLEEP_8H - SLEEP_7H));
        } else if (d >= SLEEP_6H) {
            return (int) Math.round(60 + (d - SLEEP_6H) * (85.0 - 60.0) / (SLEEP_7H - SLEEP_6H));
        } else if (d >= SLEEP_5H) {
            return (int) Math.round(30 + (d - SLEEP_5H) * (60.0 - 30.0) / (SLEEP_6H - SLEEP_5H));
        } else {
            return (int) Math.round((d / (double) SLEEP_5H) * 30);
        }
    }

    int computeRecoveryScore(Recovery recovery) {
        int soreness = nullSafe(recovery.getSorenessLevel());
        int fatigue = nullSafe(recovery.getFatigueLevel());
        int stress = nullSafe(recovery.getStressLevel());
        int hydration = nullSafe(recovery.getHydrationLevel());

        int total = (11 - soreness) + (11 - fatigue) + (11 - stress) + hydration;
        return (int) Math.round((total / 40.0) * 100);
    }

    int computeTrainingLoadScore(List<CompletedRun> runs) {
        double totalLoad = 0.0;
        for (CompletedRun run : runs) {
            double minutes = run.getDurationSeconds() / 60.0;
            int rpe = run.getRpe() != null ? run.getRpe() : DEFAULT_RPE;
            totalLoad += minutes * (rpe / 10.0);
        }
        double avgDailyLoad = totalLoad / 7.0;

        return mapLoadToScore(avgDailyLoad);
    }

    private int mapLoadToScore(double avgDailyLoad) {
        if (avgDailyLoad <= 10) {
            return (int) Math.round(100 - (avgDailyLoad / 10.0) * (100 - 85));
        } else if (avgDailyLoad <= 25) {
            return (int) Math.round(85 - ((avgDailyLoad - 10) / 15.0) * (85 - 65));
        } else if (avgDailyLoad <= 40) {
            return (int) Math.round(65 - ((avgDailyLoad - 25) / 15.0) * (65 - 40));
        } else if (avgDailyLoad <= 60) {
            return (int) Math.round(40 - ((avgDailyLoad - 40) / 20.0) * (40 - 15));
        } else {
            int score = (int) Math.round(15 - ((avgDailyLoad - 60) / 20.0) * 15);
            return Math.max(score, 0);
        }
    }

    private int nullSafe(Integer value) {
        return value != null ? value : 5;
    }

    private ReadinessScoreResponse mapToAvailableResponse(ReadinessScore score) {
        return ReadinessScoreResponse.builder()
                .status(ReadinessStatus.AVAILABLE)
                .date(score.getDate())
                .totalScore(score.getTotalScore())
                .sleepScore(score.getSleepScore())
                .recoveryScore(score.getRecoveryScore())
                .trainingLoadScore(score.getTrainingLoadScore())
                .build();
    }
}