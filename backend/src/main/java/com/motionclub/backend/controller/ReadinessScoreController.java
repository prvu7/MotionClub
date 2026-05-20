package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.ReadinessResponse;
import com.motionclub.backend.dto.response.ReadinessScoreResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.ReadinessScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/readiness")
@RequiredArgsConstructor
public class ReadinessScoreController {

    private final ReadinessScoreService readinessScoreService;

    @GetMapping("/today")
    public ResponseEntity<ReadinessScoreResponse> getTodayScore(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        ReadinessScoreResponse response = readinessScoreService.getTodayReadinessScore(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ReadinessScoreResponse>> getHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<ReadinessScoreResponse> response = readinessScoreService.getHistory(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
