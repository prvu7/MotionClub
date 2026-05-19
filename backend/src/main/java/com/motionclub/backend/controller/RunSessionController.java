package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.RunSessionRequest;
import com.motionclub.backend.dto.response.RunSessionResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.RunSessionService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    @PutMapping("/{id}")
    public ResponseEntity<RunSessionResponse> updateRunSession(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id,
            @RequestBody RunSessionRequest request) {
        RunSessionResponse response = runSessionService.updateRunSession(userDetails.getId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRunSession(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        runSessionService.deleteRunSession(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RunSessionResponse> getRunSessionById(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        RunSessionResponse response = runSessionService.getRunSessionById(userDetails.getId(), id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RunSessionResponse>> getUserRuns(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<RunSessionResponse> response = runSessionService.getRunSessionsForUser(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/range")
    public ResponseEntity<List<RunSessionResponse>> getRunsInRange(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<RunSessionResponse> response = runSessionService.getRunSessionsInRange(userDetails.getId(), from, to);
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
