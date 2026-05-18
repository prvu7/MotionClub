package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.RunnerProfileRequest;
import com.motionclub.backend.dto.response.RunnerProfileResponse;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.User;
import com.motionclub.backend.exception.ConflictException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RunnerProfileService {

    private final RunnerProfileRepository runnerProfileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public RunnerProfileResponse getMyProfile(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found. Please create one."));
        return mapToResponse(profile);
    }

    @Transactional
    public RunnerProfileResponse createProfile(Long userId, RunnerProfileRequest request) {
        if (runnerProfileRepository.existsByUserId(userId)) {
            throw new ConflictException("Runner profile already exists for this user.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        RunnerProfile profile = new RunnerProfile();
        profile.setUser(user);
        applyRequest(profile, request);

        RunnerProfile saved = runnerProfileRepository.save(profile);
        return mapToResponse(saved);
    }

    @Transactional
    public RunnerProfileResponse updateProfile(Long userId, RunnerProfileRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found. Please create one first."));

        applyRequest(profile, request);

        RunnerProfile saved = runnerProfileRepository.save(profile);
        return mapToResponse(saved);
    }

    private void applyRequest(RunnerProfile profile, RunnerProfileRequest request) {
        profile.setGender(request.getGender());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setHeightCm(request.getHeightCm());
        profile.setWeightKg(request.getWeightKg());
        profile.setExperienceLevel(request.getExperienceLevel());
        profile.setGoals(request.getGoals());
    }

    private RunnerProfileResponse mapToResponse(RunnerProfile profile) {
        return RunnerProfileResponse.builder()
                .id(profile.getId())
                .gender(profile.getGender())
                .dateOfBirth(profile.getDateOfBirth())
                .heightCm(profile.getHeightCm())
                .weightKg(profile.getWeightKg())
                .experienceLevel(profile.getExperienceLevel())
                .goals(profile.getGoals())
                .build();
    }
}
