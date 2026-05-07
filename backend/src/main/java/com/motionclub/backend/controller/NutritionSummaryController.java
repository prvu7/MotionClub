package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.NutritionSummaryResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.NutritionSummaryService;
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
@RequestMapping("/api/nutrition/summary")
@RequiredArgsConstructor
public class NutritionSummaryController {

    private final NutritionSummaryService nutritionSummaryService;

    @GetMapping("/{date}")
    public ResponseEntity<NutritionSummaryResponse> getDailySummary(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        NutritionSummaryResponse response = nutritionSummaryService.getDailySummary(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }
}
