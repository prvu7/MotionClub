package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.DoseLogRequest;
import com.motionclub.backend.dto.response.DoseActivityResponse;
import com.motionclub.backend.dto.response.DoseLogResponse;
import com.motionclub.backend.dto.response.DoseWeekSummaryResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.DoseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dose")
@RequiredArgsConstructor
public class DoseController {

    private final DoseService doseService;

    @PostMapping
    public ResponseEntity<DoseLogResponse> logDoseActivity(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody DoseLogRequest request) {
        DoseLogResponse response = doseService.logDoseActivity(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoseLogResponse> updateDoseLog(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id,
            @Valid @RequestBody DoseLogRequest request) {
        DoseLogResponse response = doseService.updateDoseLog(userDetails.getId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoseLog(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        doseService.deleteDoseLog(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("date/{date}")
    public ResponseEntity<List<DoseLogResponse>> getDoseLogsByDate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<DoseLogResponse> response = doseService.getDoseLogsByDate(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/activities")
    public ResponseEntity<List<DoseActivityResponse>> getActivities() {
        return ResponseEntity.ok(doseService.getActivities());
    }

    @GetMapping("/week-summary")
    public ResponseEntity<DoseWeekSummaryResponse> getWeekSummary(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(doseService.getWeekSummary(userDetails.getId()));
    }
}
