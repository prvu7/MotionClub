package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.RunnerProfileRequest;
import com.motionclub.backend.dto.response.RunnerProfileResponse;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.User;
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

    @Transactional
    public RunnerProfileResponse createOrUpdateProfile(Long userId, RunnerProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElse(new RunnerProfile());

        profile.setUser(user);
        profile.setGender(request.getGender());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setHeightCm(request.getHeightCm());
        profile.setWeightKg(request.getWeightKg());
        profile.setExperienceLevel(request.getExperienceLevel());
        profile.setGoals(request.getGoals());
        profile.setAvatarUrl(request.getAvatarUrl());

        RunnerProfile savedProfile = runnerProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public RunnerProfileResponse getMyProfile(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found. Please create one."));
        return mapToResponse(profile);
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
                .avatarUrl(profile.getAvatarUrl())
                .build();
    }
}
