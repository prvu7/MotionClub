package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.RecoveryRequest;
import com.motionclub.backend.dto.response.RecoveryResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.RecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recovery")
@RequiredArgsConstructor
public class RecoveryController {

    private final RecoveryService recoveryService;

    @PostMapping
    public ResponseEntity<RecoveryResponse> logRecovery(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody RecoveryRequest request) {
        RecoveryResponse response = recoveryService.logRecovery(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RecoveryResponse>> getRecoveryHistory(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<RecoveryResponse> response = recoveryService.getRecoveryHistory(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date")
    public ResponseEntity<RecoveryResponse> getRecoveryByDate(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestParam LocalDate date) {
        RecoveryResponse response = recoveryService.getRecoveryByDate(userDetails.getId(), date);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.noContent().build();
    }

    @GetMapping("/range")
    public ResponseEntity<List<RecoveryResponse>> getRecoveryByDateRange(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(recoveryService.getRecoveryByDateRange(userDetails.getId(), startDate, endDate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecoveryResponse> updateRecovery(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id,
            @Valid @RequestBody RecoveryRequest request) {
        return ResponseEntity.ok(recoveryService.updateRecovery(userDetails.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecovery(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        recoveryService.deleteRecovery(userDetails.getId(), id);
        return ResponseEntity.ok().build();
    }
}
