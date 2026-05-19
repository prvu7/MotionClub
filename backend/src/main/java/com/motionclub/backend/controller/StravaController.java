package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.StravaExchangeCodeRequest;
import com.motionclub.backend.dto.request.StravaSyncImportRequest;
import com.motionclub.backend.dto.response.StravaAuthorizeUrlResponse;
import com.motionclub.backend.dto.response.StravaConnectionStatusResponse;
import com.motionclub.backend.dto.response.StravaSyncImportResponse;
import com.motionclub.backend.dto.response.StravaSyncPreviewResponse;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.StravaConnectionService;
import com.motionclub.backend.service.StravaOAuthService;
import com.motionclub.backend.service.StravaSyncService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/strava")
@RequiredArgsConstructor
public class StravaController {

    private final StravaConnectionService stravaConnectionService;
    private final StravaOAuthService stravaOAuthService;
    private final StravaSyncService stravaSyncService;
    private final RunnerProfileRepository runnerProfileRepository;

    @GetMapping("/connection-status")
    public ResponseEntity<StravaConnectionStatusResponse> connectionStatus(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(stravaConnectionService.getStatus(userDetails.getId()));
    }

    @GetMapping("/authorize-url")
    public ResponseEntity<StravaAuthorizeUrlResponse> authorizeUrl() {
        return ResponseEntity.ok(StravaAuthorizeUrlResponse.builder()
                .authorizeUrl(stravaOAuthService.buildAuthorizeUrl())
                .build());
    }

    @PostMapping("/exchange-code")
    public ResponseEntity<StravaConnectionStatusResponse> exchangeCode(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody StravaExchangeCodeRequest request) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found for user: " + userDetails.getId()));
        stravaOAuthService.exchangeCodeAndPersist(runner, request.getCode());
        return ResponseEntity.ok(stravaConnectionService.getStatus(userDetails.getId()));
    }

    @PostMapping("/sync/preview")
    public ResponseEntity<StravaSyncPreviewResponse> syncPreview(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(stravaSyncService.preview(userDetails.getId()));
    }

    @PostMapping("/sync/import")
    public ResponseEntity<StravaSyncImportResponse> syncImport(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody StravaSyncImportRequest request) {
        return ResponseEntity.ok(stravaSyncService.importSelected(
                userDetails.getId(), request.getStravaActivityIds()));
    }

    @DeleteMapping("/connection")
    public ResponseEntity<Void> disconnect(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found for user: " + userDetails.getId()));
        stravaOAuthService.revoke(runner.getId());
        return ResponseEntity.noContent().build();
    }
}
