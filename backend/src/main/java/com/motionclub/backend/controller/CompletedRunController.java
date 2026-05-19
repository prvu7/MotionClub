package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.CompletedRunUpdateRequest;
import com.motionclub.backend.dto.response.CompletedRunResponse;
import com.motionclub.backend.dto.response.CompletedRunSliceResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.CompletedRunService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/runs/completed")
@RequiredArgsConstructor
@Validated
public class CompletedRunController {

    private final CompletedRunService completedRunService;

    @GetMapping
    public ResponseEntity<CompletedRunSliceResponse> list(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit,
            @RequestParam(defaultValue = "0") @Min(0) int offset) {
        return ResponseEntity.ok(completedRunService.listRecent(userDetails.getId(), limit, offset));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompletedRunResponse> get(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        return ResponseEntity.ok(completedRunService.getById(userDetails.getId(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompletedRunResponse> update(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id,
            @Valid @RequestBody CompletedRunUpdateRequest request) {
        return ResponseEntity.ok(completedRunService.update(userDetails.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        completedRunService.delete(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
