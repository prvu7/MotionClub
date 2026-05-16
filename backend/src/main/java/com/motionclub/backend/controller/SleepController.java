package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.SleepRequest;
import com.motionclub.backend.dto.response.SleepResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.SleepService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sleep")
@RequiredArgsConstructor
public class SleepController {

    private final SleepService sleepService;

    @PostMapping
    public ResponseEntity<SleepResponse> logSleep(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody SleepRequest request) {

        SleepResponse response = sleepService.logSleep(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SleepResponse> updateSleep(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id, @Valid @RequestBody SleepRequest request) {
        SleepResponse response = sleepService.updateSleep(userDetails.getId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSleep(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        sleepService.deleteSleep(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<SleepResponse>> getSleepHistory(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<SleepResponse> response = sleepService.getSleepHistory(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<SleepResponse> getSleepByDate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        SleepResponse response = sleepService.getSleepByDate(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest")
    public ResponseEntity<SleepResponse> getLatestSleep(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        SleepResponse response = sleepService.getLatestSleep(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/week")
    public ResponseEntity<List<SleepResponse>> getLastWeekSleep(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<SleepResponse> response = sleepService.getLastWeekSleep(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
