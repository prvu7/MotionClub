package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.InjuryRequest;
import com.motionclub.backend.dto.response.InjuryResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.InjuryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/injuries")
@RequiredArgsConstructor
public class InjuryController {

    private final InjuryService injuryService;

    @PostMapping
    public ResponseEntity<InjuryResponse> logInjury(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody InjuryRequest request) {
        InjuryResponse response = injuryService.logInjury(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<InjuryResponse>> getMyInjuries(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<InjuryResponse> response = injuryService.getInjuries(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
