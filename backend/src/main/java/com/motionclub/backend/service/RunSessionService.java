package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.RunIntervalRequest;
import com.motionclub.backend.dto.request.RunSessionRequest;
import com.motionclub.backend.dto.response.RunIntervalResponse;
import com.motionclub.backend.dto.response.RunSessionResponse;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.RunSessionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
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
        applyRequestToEntity(runSession, request);
        applyIntervalsToEntity(runSession, request.getIntervals());
        RunSession savedSession = runSessionRepository.save(runSession);

        if (shouldCountTowardsStreak(savedSession.getStatus())) {
            streakService.logActivity(runnerProfile.getId(), savedSession.getDateTime().toLocalDate(), ActivityType.TRAINING);
        }
        return mapToResponse(savedSession);
    }

    @Transactional
    public RunSessionResponse updateRunSession(Long userId, Long runId, RunSessionRequest request) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        RunSession runSession = runSessionRepository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("Run session not found."));

        if (!runSession.getRunnerProfile().getId().equals(runnerProfile.getId())) {
            throw new AccessDeniedException("You do not have access to this run session.");
        }

        SessionStatus previousStatus = runSession.getStatus();
        applyRequestToEntity(runSession, request);
        runSession.getRunIntervals().clear();
        applyIntervalsToEntity(runSession, request.getIntervals());
        RunSession savedSession = runSessionRepository.save(runSession);
        if (!shouldCountTowardsStreak(previousStatus) && shouldCountTowardsStreak(savedSession.getStatus())) {
            streakService.logActivity(runnerProfile.getId(), savedSession.getDateTime().toLocalDate(), ActivityType.TRAINING);
        }
        return mapToResponse(savedSession);
    }

    @Transactional
    public void deleteRunSession(Long userId, Long runId) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        RunSession runSession = runSessionRepository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("Run session not found."));

        if (!runSession.getRunnerProfile().getId().equals(runnerProfile.getId())) {
            throw new AccessDeniedException("You do not have access to this run session.");
        }

        runSessionRepository.delete(runSession);
    }

    @Transactional(readOnly = true)
    public RunSessionResponse getRunSessionById(Long userId, Long runId) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        RunSession runSession = runSessionRepository.findById(runId)
                .orElseThrow(() -> new ResourceNotFoundException("Run session not found."));

        if (!runSession.getRunnerProfile().getId().equals(runnerProfile.getId())) {
            throw new AccessDeniedException("You do not have access to this run session.");
        }

        return mapToResponse(runSession);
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
    public List<RunSessionResponse> getRunSessionsInRange(Long userId, LocalDate from, LocalDate to) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        return runSessionRepository
                .findAllByRunnerProfileIdAndDateTimeBetweenOrderByDateTimeAsc(runnerProfile.getId(), start, end)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RunSessionResponse getTodayPlannedRun(Long userId) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return runSessionRepository
                .findFirstByRunnerProfileIdAndStatusAndDateTimeBetweenOrderByDateTimeAsc(
                        runnerProfile.getId(), SessionStatus.PLANNED, startOfDay, endOfDay)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<RunSessionResponse> getRecentCompletedRuns(Long userId, int limit) {
        RunnerProfile runnerProfile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Athlete Profile not found."));

        return runSessionRepository
                .findByRunnerProfileIdAndStatusOrderByDateTimeDesc(
                        runnerProfile.getId(), SessionStatus.COMPLETED, PageRequest.of(0, limit))
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void applyRequestToEntity(RunSession runSession, RunSessionRequest request) {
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
    }

    private void applyIntervalsToEntity(RunSession runSession, List<RunIntervalRequest> intervalRequests) {
        if (intervalRequests == null || intervalRequests.isEmpty()) return;

        for (RunIntervalRequest intervalRequest : intervalRequests) {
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

    private boolean shouldCountTowardsStreak(SessionStatus status) {
        return status == SessionStatus.COMPLETED || status == SessionStatus.PARTIAL;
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
