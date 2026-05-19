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

@RestController
@RequestMapping("/api/readiness")
@RequiredArgsConstructor
public class ReadinessScoreController {

    private final ReadinessScoreService readinessScoreService;

    @PostMapping("/calculate")
    public ResponseEntity<ReadinessResponse> calculate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate effectiveDate = (date != null) ? date : LocalDate.now();
        ReadinessResponse response = readinessScoreService.calculateAndSave(userDetails.getId(), effectiveDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ReadinessResponse> getReadinessScore(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        ReadinessResponse response = readinessScoreService.getSavedScore(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }
}
