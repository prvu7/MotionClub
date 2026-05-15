package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.RunIntervalRequest;
import com.motionclub.backend.dto.request.RunSessionRequest;
import com.motionclub.backend.dto.response.RunIntervalResponse;
import com.motionclub.backend.dto.response.RunSessionResponse;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.RunSessionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RunSessionService {

    private final RunSessionRepository runSessionRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public RunSessionResponse createRunSession(Long userId, RunSessionRequest request) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("You must create an Athlete Profile before logging a run."));

        RunSession runSession = new RunSession();
        runSession.setRunnerProfile(runnerProfile);
        runSession.setDateTime(request.getDateTime());
        runSession.setRunType(request.getRunType());
        runSession.setStatus(request.getStatus());
        runSession.setDistanceM(request.getDistanceM());
        runSession.setDurationSeconds(request.getDurationSeconds());
        runSession.setAvgPaceSecondsPerKm(request.getAvgPaceSecondsPerKm());
        runSession.setBestPaceSecondsPerKm(request.getBestPaceSecondsPerKm());
        runSession.setElevationGainM(request.getElevationGainM());
        runSession.setElevationLossM(request.getElevationLossM());
        runSession.setAvgHeartRate(request.getAvgHeartRate());
        runSession.setMaxHeartRate(request.getMaxHeartRate());
        runSession.setAvgCadenceSpm(request.getAvgCadenceSpm());
        runSession.setCaloriesBurned(request.getCaloriesBurned());
        runSession.setRpe(request.getRpe());
        runSession.setRouteName(request.getRouteName());
        runSession.setWeatherCondition(request.getWeatherCondition());
        runSession.setSurfaceType(request.getSurfaceType());
        runSession.setNotes(request.getNotes());

        if (request.getIntervals() != null && !request.getIntervals().isEmpty()) {
            for (RunIntervalRequest intervalRequest : request.getIntervals()) {
                RunInterval interval = new RunInterval();
                interval.setRunSession(runSession);
                interval.setRepeatNumber(intervalRequest.getRepeatNumber());
                interval.setDistanceM(intervalRequest.getDistanceM());
                interval.setDurationSeconds(intervalRequest.getDurationSeconds());
                interval.setPaceSecondsPerKm(intervalRequest.getPaceSecondsPerKm());
                interval.setAvgHeartRate(intervalRequest.getAvgHeartRate());
                interval.setRestSeconds(intervalRequest.getRestSeconds());
                interval.setNotes(intervalRequest.getNotes());

                runSession.getRunIntervals().add(interval);
            }
        }

        RunSession savedSession = runSessionRepository.save(runSession);
        streakService.logActivity(runnerProfile.getId(), savedSession.getDateTime().toLocalDate(), ActivityType.TRAINING);
        return mapToResponse(savedSession);
    }

    @Transactional(readOnly = true)
    public List<RunSessionResponse> getRunSessionsForUser(Long userId) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Athlete Profile not found."));

        return runSessionRepository.findAllByRunnerProfileIdOrderByDateTimeDesc(runnerProfile.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RunSessionResponse getTodayPlannedRun(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return runSessionRepository
                .findFirstByRunnerProfileIdAndStatusAndDateTimeBetweenOrderByDateTimeAsc(
                        userId, SessionStatus.PLANNED, startOfDay, endOfDay)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<RunSessionResponse> getRecentCompletedRuns(Long userId, int limit) {
        return runSessionRepository
                .findByRunnerProfileIdAndStatusOrderByDateTimeDesc(userId, SessionStatus.COMPLETED, PageRequest.of(0, limit))
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private RunSessionResponse mapToResponse(RunSession runSession) {
        List<RunIntervalResponse> intervalResponses = runSession.getRunIntervals().stream()
                .map(i -> RunIntervalResponse.builder()
                        .id(i.getId())
                        .repeatNumber(i.getRepeatNumber())
                        .distanceM(i.getDistanceM())
                        .durationSeconds(i.getDurationSeconds())
                        .paceSecondsPerKm(i.getPaceSecondsPerKm())
                        .avgHeartRate(i.getAvgHeartRate())
                        .restSeconds(i.getRestSeconds())
                        .notes(i.getNotes())
                        .build())
                .toList();

        return RunSessionResponse.builder()
                .id(runSession.getId())
                .dateTime(runSession.getDateTime())
                .runType(runSession.getRunType())
                .status(runSession.getStatus())
                .distanceM(runSession.getDistanceM())
                .durationSeconds(runSession.getDurationSeconds())
                .avgPaceSecondsPerKm(runSession.getAvgPaceSecondsPerKm())
                .bestPaceSecondsPerKm(runSession.getBestPaceSecondsPerKm())
                .elevationGainM(runSession.getElevationGainM())
                .elevationLossM(runSession.getElevationLossM())
                .avgHeartRate(runSession.getAvgHeartRate())
                .maxHeartRate(runSession.getMaxHeartRate())
                .avgCadenceSpm(runSession.getAvgCadenceSpm())
                .caloriesBurned(runSession.getCaloriesBurned())
                .rpe(runSession.getRpe())
                .routeName(runSession.getRouteName())
                .weatherCondition(runSession.getWeatherCondition())
                .surfaceType(runSession.getSurfaceType())
                .notes(runSession.getNotes())
                .intervals(intervalResponses)
                .build();
    }
}
