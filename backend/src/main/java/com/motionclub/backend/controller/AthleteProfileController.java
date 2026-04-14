package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.AthleteProfileRequest;
import com.motionclub.backend.dto.response.AthleteProfileResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.AthleteProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class AthleteProfileController {

    private final AthleteProfileService athleteProfileService;

    @GetMapping("/me")
    public ResponseEntity<AthleteProfileResponse> getProfile(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        AthleteProfileResponse response = athleteProfileService.getMyProfile(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/me")
    public ResponseEntity<AthleteProfileResponse> saveProfile(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody AthleteProfileRequest request) {
        AthleteProfileResponse response = athleteProfileService.createOrUpdateProfile(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }
}
