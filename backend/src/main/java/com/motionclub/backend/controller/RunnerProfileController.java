package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.RunnerProfileRequest;
import com.motionclub.backend.dto.response.RunnerProfileResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.RunnerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class RunnerProfileController {

    private final RunnerProfileService runnerProfileService;

    @GetMapping("/me")
    public ResponseEntity<RunnerProfileResponse> getProfile(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        RunnerProfileResponse response = runnerProfileService.getMyProfile(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/me")
    public ResponseEntity<RunnerProfileResponse> createProfile(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody RunnerProfileRequest request) {
        RunnerProfileResponse response = runnerProfileService.createProfile(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    public ResponseEntity<RunnerProfileResponse> updateProfile(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody RunnerProfileRequest request) {
        RunnerProfileResponse response = runnerProfileService.updateProfile(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }
}
