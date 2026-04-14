package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.AthleteProfileRequest;
import com.motionclub.backend.dto.response.AthleteProfileResponse;
import com.motionclub.backend.entity.AthleteProfile;
import com.motionclub.backend.entity.User;
import com.motionclub.backend.repository.AthleteProfileRepository;
import com.motionclub.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AthleteProfileService {

    private final AthleteProfileRepository athleteProfileRepository;
    private final UserRepository userRepository;

    @Transactional
    public AthleteProfileResponse createOrUpdateProfile(Long userId, AthleteProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        AthleteProfile profile = athleteProfileRepository.findByUserId(userId)
                .orElse(new AthleteProfile());

        profile.setUser(user);
        profile.setGender(request.getGender());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setHeightCm(request.getHeightCm());
        profile.setWeightKg(request.getWeightKg());
        profile.setExperienceLevel(request.getExperienceLevel());
        profile.setGoals(request.getGoals());
        profile.setAvatarUrl(request.getAvatarUrl());

        AthleteProfile savedProfile = athleteProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional
    public AthleteProfileResponse getMyProfile(Long userId) {
        AthleteProfile profile = athleteProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found. Please create one."));
        return mapToResponse(profile);
    }

    private AthleteProfileResponse mapToResponse(AthleteProfile profile) {
        return AthleteProfileResponse.builder()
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
