package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.DoseLogRequest;
import com.motionclub.backend.dto.response.DoseLogResponse;
import com.motionclub.backend.entity.ActivityType;
import com.motionclub.backend.entity.DoseActivity;
import com.motionclub.backend.entity.DoseLog;
import com.motionclub.backend.entity.RunnerProfile;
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
                .orElseThrow(() -> new RuntimeException("Runner Profile not found."));

        DoseActivity activity = doseActivityRepository.findById(request.getDoseActivityId())
                .orElseThrow(() -> new RuntimeException("DOSE Activity not found."));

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

    @Transactional(readOnly = true)
    public List<DoseLogResponse> getDoseLogsByDate(Long userId, LocalDate date) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        return doseLogRepository.findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(profile.getId(), date)
                .stream()
                .map(this::mapToResponse)
                .toList();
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
}
