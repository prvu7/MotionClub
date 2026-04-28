package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.StreakResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.StreakService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/streaks")
@RequiredArgsConstructor
public class StreakController {

    private final StreakService streakService;

    @GetMapping
    public ResponseEntity<StreakResponse> getStreakData(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        StreakResponse response = streakService.getStreakData(userDetails.getId(), LocalDate.now());
        return ResponseEntity.ok(response);
    }
}
