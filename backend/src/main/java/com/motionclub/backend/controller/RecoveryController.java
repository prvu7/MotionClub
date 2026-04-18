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
}
