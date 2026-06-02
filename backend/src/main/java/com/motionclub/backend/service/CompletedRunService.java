package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.CompletedRunUpdateRequest;
import com.motionclub.backend.dto.response.CompletedRunResponse;
import com.motionclub.backend.dto.response.CompletedRunSliceResponse;
import com.motionclub.backend.entity.CompletedRun;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.CompletedRunRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompletedRunService {

    private final CompletedRunRepository completedRunRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional(readOnly = true)
    public CompletedRunSliceResponse listRecent(Long userId, int limit, int offset, LocalDateTime since) {
        RunnerProfile runner = getRunnerProfile(userId);

        int pageIndex = offset / Math.max(limit, 1);
        PageRequest page = PageRequest.of(pageIndex, limit);

        Slice<CompletedRun> slice = (since == null)
                ? completedRunRepository.findAllByRunnerProfileIdOrderByStartedAtDesc(runner.getId(), page)
                : completedRunRepository.findAllByRunnerProfileIdAndStartedAtGreaterThanEqualOrderByStartedAtDesc(runner.getId(), since, page);

        return CompletedRunSliceResponse.builder()
                .items(slice.stream().map(this::mapToResponse).toList())
                .hasMore(slice.hasNext())
                .build();
    }

    @Transactional(readOnly = true)
    public CompletedRunResponse getById(Long userId, Long completedRunId) {
        RunnerProfile runner = getRunnerProfile(userId);

        CompletedRun completedRun = completedRunRepository
                .findByIdAndRunnerProfileId(completedRunId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Completed run not found with id: " + completedRunId));

        return mapToResponse(completedRun);
    }

    @Transactional
    public CompletedRunResponse update(Long userId, Long completedRunId, CompletedRunUpdateRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);

        CompletedRun completedRun = completedRunRepository
                .findByIdAndRunnerProfileId(completedRunId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Completed run not found with id: " + completedRunId));

        completedRun.setRunType(request.getRunType());
        completedRun.setRpe(request.getRpe());
        completedRun.setNotes(request.getNotes());

        CompletedRun saved = completedRunRepository.save(completedRun);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long userId, Long completedRunId) {
        RunnerProfile runner = getRunnerProfile(userId);

        CompletedRun completedRun = completedRunRepository
                .findByIdAndRunnerProfileId(completedRunId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Completed run not found with id: " + completedRunId));

        completedRunRepository.delete(completedRun);
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    CompletedRunResponse mapToResponse(CompletedRun run) {
        return CompletedRunResponse.builder()
                .id(run.getId())
                .stravaActivityId(run.getStravaActivityId())
                .name(run.getName())
                .runType(run.getRunType())
                .startedAt(run.getStartedAt())
                .distanceMeters(run.getDistanceMeters())
                .durationSeconds(run.getDurationSeconds())
                .avgPaceSecondsPerKm(run.getAvgPaceSecondsPerKm())
                .maxPaceSecondsPerKm(run.getMaxPaceSecondsPerKm())
                .elevationGainMeters(run.getElevationGainMeters())
                .elevHighMeters(run.getElevHighMeters())
                .elevLowMeters(run.getElevLowMeters())
                .avgHr(run.getAvgHr())
                .maxHr(run.getMaxHr())
                .mapPolyline(run.getMapPolyline())
                .manual(run.getManual())
                .rpe(run.getRpe())
                .notes(run.getNotes())
                .importedAt(run.getImportedAt())
                .updatedAt(run.getUpdatedAt())
                .build();
    }
}