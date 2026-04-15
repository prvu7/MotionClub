package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.RunSessionRequest;
import com.motionclub.backend.dto.response.RunSessionResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.RunSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/runs")
@RequiredArgsConstructor
public class RunSessionController {

    private final RunSessionService runSessionService;

    @PostMapping
    public ResponseEntity<RunSessionResponse> createRunSession(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody RunSessionRequest request) {
        RunSessionResponse response = runSessionService.createRunSession(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RunSessionResponse>> getUserRuns(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<RunSessionResponse> response = runSessionService.getRunSessionsForUser(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
