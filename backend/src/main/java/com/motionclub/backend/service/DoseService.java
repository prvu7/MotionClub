package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.DoseLogRequest;
import com.motionclub.backend.dto.response.DoseActivityResponse;
import com.motionclub.backend.dto.response.DoseLogResponse;
import com.motionclub.backend.dto.response.DoseWeekSummaryResponse;
import com.motionclub.backend.entity.*;
import com.motionclub.backend.exception.ForbiddenAccessException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.DoseActivityRepository;
import com.motionclub.backend.repository.DoseLogRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoseService {

    private final DoseLogRepository doseLogRepository;
    private final DoseActivityRepository doseActivityRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public DoseLogResponse logDoseActivity(Long userId, DoseLogRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        DoseActivity activity = doseActivityRepository.findById(request.getDoseActivityId())
                .orElseThrow(() -> new ResourceNotFoundException("DOSE Activity not found."));

        DoseLog doseLog = new DoseLog();
        doseLog.setRunnerProfile(profile);
        doseLog.setDoseActivity(activity);
        doseLog.setLogDate(request.getLogDate());
        doseLog.setIntensity(request.getIntensity());
        doseLog.setNotes(request.getNotes());

        DoseLog savedDose = doseLogRepository.save(doseLog);
        streakService.logActivity(profile.getId(), request.getLogDate(), ActivityType.DOSE);
        return mapToResponse(savedDose);
    }

    @Transactional
    public DoseLogResponse updateDoseLog(Long userId, Long logId, DoseLogRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        DoseLog log = doseLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("DOSE log not found."));

        if (!log.getRunnerProfile().getId().equals(profile.getId())) {
            throw new ForbiddenAccessException("Not authorized to modify this log.");
        }

        DoseActivity activity = doseActivityRepository.findById(request.getDoseActivityId())
                .orElseThrow(() -> new ResourceNotFoundException("DOSE Activity not found."));

        log.setDoseActivity(activity);
        log.setLogDate(request.getLogDate());
        log.setIntensity(request.getIntensity());
        log.setNotes(request.getNotes());

        return mapToResponse(doseLogRepository.save(log));
    }

    @Transactional
    public void deleteDoseLog(Long userId, Long logId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        DoseLog log = doseLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("DOSE log not found."));

        if (!log.getRunnerProfile().getId().equals(profile.getId())) {
            throw new ForbiddenAccessException("Not authorized to delete this log.");
        }
        doseLogRepository.delete(log);
    }

    @Transactional(readOnly = true)
    public List<DoseLogResponse> getDoseLogsByDate(Long userId, LocalDate date) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        return doseLogRepository.findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(profile.getId(), date)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DoseActivityResponse> getActivities() {
        return doseActivityRepository
                .findAllByIsActiveTrueOrderByHormoneTypeAscActivityNameAsc()
                .stream()
                .map(this::mapActivityToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DoseWeekSummaryResponse getWeekSummary(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(6);

        List<DoseLog> logs = doseLogRepository
                .findAllByRunnerProfileIdAndLogDateBetween(profile.getId(), from, to);

        int dopamine = 0, oxytocin = 0, serotonin = 0, endorphin = 0;
        for (DoseLog log : logs) {
            HormoneType type = log.getDoseActivity().getHormoneType();
            switch (type) {
                case DOPAMINE -> dopamine++;
                case OXYTOCIN -> oxytocin++;
                case SEROTONIN -> serotonin++;
                case ENDORPHIN -> endorphin++;
            }
        }

        return DoseWeekSummaryResponse.builder()
                .from(from)
                .to(to)
                .dopamineCount(dopamine)
                .oxytocinCount(oxytocin)
                .serotoninCount(serotonin)
                .endorphinCount(endorphin)
                .totalLogs(logs.size())
                .build();
    }

    private DoseLogResponse mapToResponse(DoseLog log) {
        return DoseLogResponse.builder()
                .id(log.getId())
                .doseActivityId(log.getDoseActivity().getId())
                .hormoneType(log.getDoseActivity().getHormoneType())
                .activityName(log.getDoseActivity().getActivityName())
                .logDate(log.getLogDate())
                .intensity(log.getIntensity())
                .notes(log.getNotes())
                .build();
    }

    private DoseActivityResponse mapActivityToResponse(DoseActivity activity) {
        return DoseActivityResponse.builder()
                .id(activity.getId())
                .hormoneType(activity.getHormoneType())
                .activityName(activity.getActivityName())
                .description(activity.getDescription())
                .category(activity.getCategory())
                .build();
    }
}
