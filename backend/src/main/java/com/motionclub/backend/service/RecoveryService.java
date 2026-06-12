package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.RecoveryRequest;
import com.motionclub.backend.dto.response.RecoveryResponse;
import com.motionclub.backend.entity.Recovery;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ConflictException;
import com.motionclub.backend.exception.ForbiddenAccessException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.RecoveryRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecoveryService {

    private final RecoveryRepository recoveryRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public RecoveryResponse logRecovery(Long userId, RecoveryRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner Profile not found."));

        if (recoveryRepository.findByRunnerProfileIdAndDate(profile.getId(), request.getDate()).isPresent()) {
            throw new ConflictException("A recovery log already exists for this date.");
        }

        Recovery recovery = new Recovery();
        recovery.setRunnerProfile(profile);
        recovery.setDate(request.getDate());
        recovery.setSorenessLevel(request.getSorenessLevel());
        recovery.setFatigueLevel(request.getFatigueLevel());
        recovery.setStressLevel(request.getStressLevel());
        recovery.setHydrationLevel(request.getHydrationLevel());
        recovery.setNotes(request.getNotes());

        Recovery savedRecovery = recoveryRepository.save(recovery);
        return mapToResponse(savedRecovery);
    }

    @Transactional(readOnly = true)
    public List<RecoveryResponse> getRecoveryHistory(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        return recoveryRepository.findAllByRunnerProfileIdOrderByDateDesc(profile.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RecoveryResponse getRecoveryByDate(Long userId, LocalDate date) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        return recoveryRepository.findByRunnerProfileIdAndDate(profile.getId(), date)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<RecoveryResponse> getRecoveryByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        return recoveryRepository.findAllByRunnerProfileIdAndDateBetweenOrderByDateAsc(profile.getId(), startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RecoveryResponse updateRecovery(Long userId, Long recoveryId, RecoveryRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        Recovery recovery = recoveryRepository.findById(recoveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery log not found."));

        if (!recovery.getRunnerProfile().getId().equals(profile.getId())) {
            throw new ForbiddenAccessException("You do not own this recovery log.");
        }

        recovery.setDate(request.getDate());
        recovery.setSorenessLevel(request.getSorenessLevel());
        recovery.setFatigueLevel(request.getFatigueLevel());
        recovery.setStressLevel(request.getStressLevel());
        recovery.setHydrationLevel(request.getHydrationLevel());
        recovery.setNotes(request.getNotes());

        return mapToResponse(recoveryRepository.save(recovery));
    }

    @Transactional
    public void deleteRecovery(Long userId, Long recoveryId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found."));

        Recovery recovery = recoveryRepository.findById(recoveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery log not found."));

        if (!recovery.getRunnerProfile().getId().equals(profile.getId())) {
            throw new ForbiddenAccessException("You do not own this recovery log.");
        }
        recoveryRepository.delete(recovery);
    }

    private RecoveryResponse mapToResponse(Recovery recovery) {
        return RecoveryResponse.builder()
                .id(recovery.getId())
                .date(recovery.getDate())
                .sorenessLevel(recovery.getSorenessLevel())
                .fatigueLevel(recovery.getFatigueLevel())
                .stressLevel(recovery.getStressLevel())
                .hydrationLevel(recovery.getHydrationLevel())
                .notes(recovery.getNotes())
                .build();
    }
}