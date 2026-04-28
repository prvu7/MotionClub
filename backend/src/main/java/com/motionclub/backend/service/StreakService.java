package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.StreakResponse;
import com.motionclub.backend.entity.ActivityType;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.Streak;
import com.motionclub.backend.entity.StreakLog;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.StreakLogRepository;
import com.motionclub.backend.repository.StreakRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class StreakService {

    private final StreakRepository streakRepository;
    private final StreakLogRepository streakLogRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional
    public void logActivity(Long runnerProfileId, LocalDate date, ActivityType activityType) {

        RunnerProfile runnerProfile = runnerProfileRepository.findById(runnerProfileId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        StreakLog streakLog = streakLogRepository.findByRunnerProfileIdAndLogDate(runnerProfileId, date)
                .orElseGet(() -> {
                    StreakLog newStreakLog = new StreakLog();
                    newStreakLog.setRunnerProfile(runnerProfile);
                    newStreakLog.setLogDate(date);
                    return newStreakLog;
                });

        switch (activityType) {
            case TRAINING -> streakLog.setTrainingLogged(true);
            case NUTRITION -> streakLog.setNutritionLogged(true);
            case SLEEP -> streakLog.setSleepLogged(true);
            case DOSE -> streakLog.setDoseLogged(true);
        }

        if (streakLog.isPerfectDay() && !streakLog.isCompleted()) {
            streakLog.setCompleted(true);
            updateStreak(runnerProfile, date);
        }
        streakLogRepository.save(streakLog);
    }

    @Transactional(readOnly = true)
    public StreakResponse getStreakData(Long userId, LocalDate today) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        Streak streak = streakRepository.findByRunnerProfileId(runnerProfile.getId())
                .orElseGet(() -> {
                    Streak newStreak = new Streak();
                    newStreak.setCurrentStreak(0);
                    newStreak.setLongestStreak(0);
                    newStreak.setTotalPerfectDays(0);
                    return newStreak;
                });

        StreakLog streakLog = streakLogRepository.findByRunnerProfileIdAndLogDate(runnerProfile.getId(), today)
                .orElseGet(StreakLog::new);

        return mapToResponse(streak, streakLog);
    }

    private void updateStreak(RunnerProfile runnerProfile, LocalDate today) {
        Streak streak = streakRepository.findByRunnerProfileId(runnerProfile.getId())
                .orElseGet(() -> {
                    Streak newStreak = new Streak();
                    newStreak.setRunnerProfile(runnerProfile);
                    return newStreak;
                });

        streak.setTotalPerfectDays(streak.getTotalPerfectDays() + 1);
        LocalDate lastPerfectDay = streak.getLastPerfectDate();
        if (lastPerfectDay != null && lastPerfectDay.equals(today.minusDays(1))) {
            streak.setCurrentStreak(streak.getCurrentStreak() + 1);
        } else if (lastPerfectDay == null && lastPerfectDay.isBefore(today.minusDays(1))) {
            streak.setCurrentStreak(1);
        }

        if (streak.getCurrentStreak() > streak.getLongestStreak()) {
            streak.setLongestStreak(streak.getCurrentStreak());
        }

        streak.setLastPerfectDate(today);
        streakRepository.save(streak);
    }

    private StreakResponse mapToResponse(Streak streak, StreakLog streakLog) {
        return StreakResponse.builder()
                .currentStreak(streak.getCurrentStreak())
                .longestStreak(streak.getLongestStreak())
                .totalPerfectDays(streak.getTotalPerfectDays())
                .trainingLogged(streakLog.isTrainingLogged())
                .nutritionLogged(streakLog.isNutritionLogged())
                .sleepLogged(streakLog.isSleepLogged())
                .doseLogged(streakLog.isDoseLogged())
                .isTodayCompleted(streakLog.isCompleted())
                .build();
    }
}
