package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.PlannedRunRequest;
import com.motionclub.backend.dto.response.PlannedRunResponse;
import com.motionclub.backend.entity.PlannedRun;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.IncompleteDataException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.PlannedRunRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlannedRunService {

    private static final int WINDOW_DAYS = 7;

    private final PlannedRunRepository plannedRunRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional(readOnly = true)
    public List<PlannedRunResponse> getWindow(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate windowEnd = today.plusDays(WINDOW_DAYS - 1);

        return plannedRunRepository
                .findAllByRunnerProfileIdAndPlannedDateBetweenOrderByPlannedDateAsc(
                        runner.getId(), today, windowEnd)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PlannedRunResponse create(Long userId, PlannedRunRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);
        validateDateInWindow(request.getPlannedDate());

        PlannedRun plannedRun = new PlannedRun();
        plannedRun.setRunnerProfile(runner);
        applyRequest(plannedRun, request);

        PlannedRun saved = plannedRunRepository.save(plannedRun);
        return mapToResponse(saved);
    }

    @Transactional
    public PlannedRunResponse update(Long userId, Long plannedRunId, PlannedRunRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);

        PlannedRun plannedRun = plannedRunRepository
                .findByIdAndRunnerProfileId(plannedRunId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Planned run not found with id: " + plannedRunId));
        if (plannedRun.getPlannedDate().isBefore(LocalDate.now())) {
            throw new IncompleteDataException("Cannot edit a planned run from the past");
        }

        validateDateInWindow(request.getPlannedDate());
        applyRequest(plannedRun, request);
        PlannedRun saved = plannedRunRepository.save(plannedRun);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long userId, Long plannedRunId) {
        RunnerProfile runner = getRunnerProfile(userId);

        PlannedRun plannedRun = plannedRunRepository
                .findByIdAndRunnerProfileId(plannedRunId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Planned run not found with id: " + plannedRunId));

        if (plannedRun.getPlannedDate().isBefore(LocalDate.now())) {
            throw new IncompleteDataException("Cannot delete a planned run from the past");
        }

        plannedRunRepository.delete(plannedRun);
    }

    private void validateDateInWindow(LocalDate plannedDate) {
        LocalDate today = LocalDate.now();
        LocalDate windowEnd = today.plusDays(WINDOW_DAYS - 1);
        if (plannedDate.isBefore(today) || plannedDate.isAfter(windowEnd)) {
            throw new IncompleteDataException(
                    "Planned date must be within the next " + WINDOW_DAYS + " days "
                            + "(" + today + " to " + windowEnd + ")");
        }
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found for user: " + userId));
    }

    private void applyRequest(PlannedRun plannedRun, PlannedRunRequest request) {
        plannedRun.setRunType(request.getRunType());
        plannedRun.setPlannedDate(request.getPlannedDate());
        plannedRun.setTargetDistanceM(request.getTargetDistanceM());
        plannedRun.setNotes(request.getNotes());
    }

    private PlannedRunResponse mapToResponse(PlannedRun plannedRun) {
        return PlannedRunResponse.builder()
                .id(plannedRun.getId())
                .runType(plannedRun.getRunType())
                .plannedDate(plannedRun.getPlannedDate())
                .targetDistanceM(plannedRun.getTargetDistanceM())
                .notes(plannedRun.getNotes())
                .createdAt(plannedRun.getCreatedAt())
                .updatedAt(plannedRun.getUpdatedAt())
                .build();
    }
}
