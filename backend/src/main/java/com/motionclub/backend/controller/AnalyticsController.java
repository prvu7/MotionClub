package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.CumulativeDistanceResponse;
import com.motionclub.backend.dto.response.HeatmapResponse;
import com.motionclub.backend.dto.response.PaceTrendResponse;
import com.motionclub.backend.dto.response.RunTypeBreakdownResponse;
import com.motionclub.backend.dto.response.VolumeComparisonResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.AnalyticsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.motionclub.backend.dto.response.AcwrResponse;
import com.motionclub.backend.dto.response.SleepRpeCorrelationResponse;
import com.motionclub.backend.dto.response.CareerMilestonesResponse;
import com.motionclub.backend.dto.response.TrainingAdherenceResponse;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Validated
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/volume")
    public ResponseEntity<VolumeComparisonResponse> getVolumeComparison(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "7") @Min(7) @Max(7) int windowDays) {
        return ResponseEntity.ok(analyticsService.getVolumeComparison(userDetails.getId(), windowDays));
    }

    @GetMapping("/acwr")
    public ResponseEntity<AcwrResponse> getAcwr(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getAcwr(userDetails.getId()));
    }

    @GetMapping("/sleep-rpe")
    public ResponseEntity<SleepRpeCorrelationResponse> getSleepRpeCorrelation(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getSleepRpeCorrelation(userDetails.getId()));
    }

    @GetMapping("/cumulative")
    public ResponseEntity<CumulativeDistanceResponse> getCumulativeDistance(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "7") @Min(7) @Max(7) int windowDays) {
        return ResponseEntity.ok(analyticsService.getCumulativeDistance(userDetails.getId(), windowDays));
    }

    @GetMapping("/pace-trend")
    public ResponseEntity<PaceTrendResponse> getPaceTrend(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getPaceTrend(userDetails.getId()));
    }

    @GetMapping("/run-type-breakdown")
    public ResponseEntity<RunTypeBreakdownResponse> getRunTypeBreakdown(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getRunTypeBreakdown(userDetails.getId()));
    }

    @GetMapping("/heatmap")
    public ResponseEntity<HeatmapResponse> getHeatmap(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getHeatmap(userDetails.getId()));
    }

    @GetMapping("/milestones")
    public ResponseEntity<CareerMilestonesResponse> getCareerMilestones(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getCareerMilestones(userDetails.getId()));
    }

    @GetMapping("/adherence")
    public ResponseEntity<TrainingAdherenceResponse> getWorkoutAdherence(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(analyticsService.getWorkoutAdherence(userDetails.getId()));
    }
}