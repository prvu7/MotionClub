package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.InjuryRequest;
import com.motionclub.backend.dto.response.InjuryResponse;
import com.motionclub.backend.entity.Injury;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.repository.InjuryRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InjuryService {

    private final InjuryRepository injuryRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional
    public InjuryResponse logInjury(Long userId, InjuryRequest request) {

        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        if (request.getRecoveredOn() != null && request.getRecoveredOn().isBefore(request.getOccurredOn())) {
            throw new RuntimeException("recovery date cannot be before the date the injury occurred.");
        }

        Injury injury = new Injury();
        injury.setRunnerProfile(profile);
        injury.setBodyPart(request.getBodyPart());
        injury.setInjuryType(request.getInjuryType());
        injury.setSeverity(request.getSeverity());
        injury.setOccurredOn(request.getOccurredOn());
        injury.setRecoveredOn(request.getRecoveredOn());
        injury.setIsActive(request.getRecoveredOn() == null);
        injury.setNotes(request.getNotes());

        Injury savedInjury = injuryRepository.save(injury);
        return mapToResponse(savedInjury);
    }

    @Transactional(readOnly = true)
    public List<InjuryResponse> getInjuries(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        return injuryRepository.findAllByRunnerProfileIdOrderByOccurredOnDesc(profile.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InjuryResponse mapToResponse(Injury injury) {
        return InjuryResponse.builder()
                .id(injury.getId())
                .bodyPart(injury.getBodyPart())
                .injuryType(injury.getInjuryType())
                .severity(injury.getSeverity())
                .occurredOn(injury.getOccurredOn())
                .recoveredOn(injury.getRecoveredOn())
                .isActive(injury.getIsActive())
                .notes(injury.getNotes())
                .build();
    }
}
