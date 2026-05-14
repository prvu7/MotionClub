package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.RunSessionRequest;
import com.motionclub.backend.dto.response.RunSessionResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.RunSessionService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/runs")
@RequiredArgsConstructor
@Validated
public class RunSessionController {

    private final RunSessionService runSessionService;

    @PostMapping
    public ResponseEntity<RunSessionResponse> createRunSession(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody RunSessionRequest request) {
        RunSessionResponse response = runSessionService.createRunSession(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RunSessionResponse>> getUserRuns(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<RunSessionResponse> response = runSessionService.getRunSessionsForUser(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/today")
    public ResponseEntity<RunSessionResponse> getTodayPlannedRunSession(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        RunSessionResponse response = runSessionService.getTodayPlannedRun(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<RunSessionResponse>> getRecentCompletedRuns(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "4") @Min(1) @Max(20) int limit) {
        List<RunSessionResponse> response = runSessionService.getRecentCompletedRuns(userDetails.getId(), limit);
        return ResponseEntity.ok(response);
    }
}
