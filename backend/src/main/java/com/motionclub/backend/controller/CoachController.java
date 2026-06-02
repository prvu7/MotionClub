package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.CoachSummaryResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.CoachSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coach")
@RequiredArgsConstructor
public class CoachController {

    private final CoachSummaryService coachSummaryService;

    @GetMapping("/today")
    public ResponseEntity<CoachSummaryResponse> getToday(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(coachSummaryService.getToday(userDetails.getId()));
    }

    @PostMapping("/today/generate")
    public ResponseEntity<CoachSummaryResponse> generateToday(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(coachSummaryService.generateToday(userDetails.getId()));
    }
}
