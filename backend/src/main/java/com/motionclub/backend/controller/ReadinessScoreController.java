package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.ReadinessScoreResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.ReadinessScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/readiness")
@RequiredArgsConstructor
public class ReadinessScoreController {

    private final ReadinessScoreService readinessScoreService;

    @GetMapping("/date/{date}")
    public ResponseEntity<ReadinessScoreResponse> getReadinessScore(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate date) {

        ReadinessScoreResponse response = readinessScoreService.calculateAndGetScore(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }
}
