package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.StreakCalendarDayResponse;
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
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
            onPerfectDay(runnerProfile, date);
        }
        streakLogRepository.save(streakLog);
    }

    @Transactional
    public void markRestDay(Long userId, LocalDate today) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        if (!today.equals(LocalDate.now())) {
            throw new IllegalArgumentException("Rest day can only be marked for today.");
        }

        StreakLog streakLog = streakLogRepository.findByRunnerProfileIdAndLogDate(runnerProfile.getId(), today)
                .orElseGet(() -> {
                    StreakLog newLog = new StreakLog();
                    newLog.setRunnerProfile(runnerProfile);
                    newLog.setLogDate(today);
                    return newLog;
                });

        if (streakLog.isRestDay()) {
            return;
        }
        streakLog.setRestDay(true);

        if (streakLog.isPerfectDay() && !streakLog.isCompleted()) {
            streakLog.setCompleted(true);
            onPerfectDay(runnerProfile, today);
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

        return mapToResponse(streak, streakLog, today);
    }

    @Transactional(readOnly = true)
    public List<StreakCalendarDayResponse> getCalendar(Long userId, YearMonth yearMonth) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();

        List<StreakLog> logs = streakLogRepository
                .findByRunnerProfileIdAndLogDateBetween(runnerProfile.getId(), firstDay, lastDay);

        Map<LocalDate, StreakLog> logsByDate = logs.stream()
                .collect(Collectors.toMap(StreakLog::getLogDate, l -> l));

        return firstDay.datesUntil(lastDay.plusDays(1))
                .map(date -> {
                    StreakLog log = logsByDate.get(date);
                    int count = countLogged(log);
                    return StreakCalendarDayResponse.builder()
                            .date(date)
                            .loggedCount(count)
                            .isPerfect(count == 4)
                            .isRestDay(log != null && log.isRestDay())
                            .build();
                })
                .toList();
    }

    private int countLogged(StreakLog log) {
        if (log == null) return 0;
        int count = 0;
        if (log.isTrainingLogged() || log.isRestDay()) count++;
        if (log.isNutritionLogged()) count++;
        if (log.isSleepLogged()) count++;
        if (log.isDoseLogged()) count++;
        return count;
    }

    private void onPerfectDay(RunnerProfile runnerProfile, LocalDate date) {
        Streak streak = streakRepository.findByRunnerProfileId(runnerProfile.getId())
                .orElseGet(() -> {
                    Streak newStreak = new Streak();
                    newStreak.setRunnerProfile(runnerProfile);
                    return newStreak;
                });

        streak.setTotalPerfectDays(streak.getTotalPerfectDays() + 1);

        if (date.equals(LocalDate.now())) {
            LocalDate lastPerfect = streak.getLastPerfectDate();
            LocalDate yesterday = date.minusDays(1);

            if (lastPerfect == null || lastPerfect.isBefore(yesterday)) {
                streak.setCurrentStreak(1);
            } else if (lastPerfect.equals(yesterday)) {
                streak.setCurrentStreak(streak.getCurrentStreak() + 1);
            }

            if (streak.getCurrentStreak() > streak.getLongestStreak()) {
                streak.setLongestStreak(streak.getCurrentStreak());
            }
            streak.setLastPerfectDate(date);
        }
        streakRepository.save(streak);
    }

    private int effectiveCurrentStreak(Streak streak, LocalDate today) {
        LocalDate lastPerfect = streak.getLastPerfectDate();
        if (lastPerfect == null) return 0;
        if (lastPerfect.isBefore(today.minusDays(1))) return 0;
        return streak.getCurrentStreak();
    }

    private StreakResponse mapToResponse(Streak streak, StreakLog streakLog, LocalDate today) {
        return StreakResponse.builder()
                .currentStreak(effectiveCurrentStreak(streak, today))
                .longestStreak(streak.getLongestStreak())
                .totalPerfectDays(streak.getTotalPerfectDays())
                .lastPerfectDate(streak.getLastPerfectDate())
                .trainingLogged(streakLog.isTrainingLogged())
                .nutritionLogged(streakLog.isNutritionLogged())
                .sleepLogged(streakLog.isSleepLogged())
                .doseLogged(streakLog.isDoseLogged())
                .isRestDay(streakLog.isRestDay())
                .isTodayCompleted(streakLog.isCompleted())
                .build();
    }
}
