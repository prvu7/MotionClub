package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.PlannedRunRequest;
import com.motionclub.backend.dto.response.PlannedRunResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.PlannedRunService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/runs/planned")
@RequiredArgsConstructor
public class PlannedRunController {

    private final PlannedRunService plannedRunService;

    @GetMapping
    public ResponseEntity<List<PlannedRunResponse>> getWindow(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(plannedRunService.getWindow(userDetails.getId()));
    }

    @PostMapping
    public ResponseEntity<PlannedRunResponse> create(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody PlannedRunRequest request) {
        return ResponseEntity.ok(plannedRunService.create(userDetails.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlannedRunResponse> update(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id,
            @Valid @RequestBody PlannedRunRequest request) {
        return ResponseEntity.ok(plannedRunService.update(userDetails.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        plannedRunService.delete(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
